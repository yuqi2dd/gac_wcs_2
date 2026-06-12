import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, inject, signal, OnInit, ChangeDetectorRef, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators, ValidatorFn, AbstractControl, ValidationErrors } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize, take } from 'rxjs/operators';

import { TabActionService } from '@app/core/services/common/tab-action.service';
import { TabModel, TabService } from '@app/core/services/common/tab.service';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzSpinModule } from 'ng-zorro-antd/spin';

import { DataSelectorColumn, DataSelectorRowInitResponse, DataSelectorRowSaveRequest, SelectorCondition, SmsRuleConditionService } from './sms-rule-condition.service';

/**
 * 表单中的统一项定义（single 或 range）。
 * 组件根据此结构渲染不同模板。
 */
export interface FormItem {
  type: 'single' | 'range';
  /** single 模式：原始 conDef index；range 模式：fromIndex */
  fromIndex: number;
  /** range 模式：toIndex（single 模式为 -1） */
  toIndex: number;
  /** 显示标签（des） */
  label: string;
  /** range 模式的 baseName（如 OVERDUE_DD）；single 模式的 name（如 RISK_LEVEL） */
  baseName: string;
  /** 数据类型 */
  dataType: string;
  /** 是否必填 */
  required: boolean;
}

/** 范围字段的自定义校验器：from <= to */
function rangeValidator(dataType: string): ValidatorFn {
  return (group: AbstractControl): ValidationErrors | null => {
    const fromVal = group.get('fromValue')?.value;
    const toVal = group.get('toValue')?.value;
    if (!fromVal || !toVal) {
      return null; // 只在两个值都有时才校验
    }
    let from: number;
    let to: number;
    if (dataType === 'BigDecimal') {
      from = parseFloat(fromVal);
      to = parseFloat(toVal);
    } else {
      from = parseInt(fromVal, 10);
      to = parseInt(toVal, 10);
    }
    if (isNaN(from) || isNaN(to)) {
      return null;
    }
    return from > to ? { rangeInvalid: true } : null;
  };
}

@Component({
  selector: 'app-sms-rule-condition',
  templateUrl: './sms-rule-condition.component.html',
  styleUrl: './sms-rule-condition.component.less',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, ReactiveFormsModule, TranslatePipe, NzFormModule, NzInputModule, NzSelectModule, NzButtonModule, NzGridModule, NzSpinModule]
})
export class SmsRuleConditionComponent implements OnInit {
  loading = signal<boolean>(false);
  isEditMode = signal<boolean>(false);

  tableId = signal<string>('');
  rowId = signal<string>('');

  apiData = signal<DataSelectorRowInitResponse | null>(null);
  conDef = signal<SelectorCondition[]>([]);
  resultList = signal<NzSafeAny[]>([]);

  /** 合并后的表单项列表（驱动模板渲染） */
  formItems = signal<FormItem[]>([]);

  form!: FormGroup;

  private message = inject(NzMessageService);
  private fb = inject(FormBuilder);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private tabService = inject(TabService);
  private tabActionService = inject(TabActionService);
  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private smsRuleConditionService = inject(SmsRuleConditionService);
  private i18nService = inject(I18nService);
  // 當前路徑（對應自身 tab 的 path）
  private currentPath = '/default/rule-manager/sms-rule/condition';
  // 目標路徑（已開啟的 Component B 的 tab path）
  private targetPath = '/default/rule-manager/sms-rule';
  private currentTabs: TabModel[] = [];
  ngOnInit(): void {
    this.initForm();
    this.i18nService.locale$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.refreshConditionLabels();
    });

    const routeData = this.route.snapshot.data;
    this.tableId.set(routeData['tableId'] || '');
    this.rowId.set(this.route.snapshot.queryParams['rowId'] || '');
    const tableId = this.tableId();
    const rowId = this.rowId();
    // ✅ 訂閱並快取當前 tab 列表
    this.tabService
      .getTabArray$()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(tabs => {
        this.currentTabs = tabs;
        if (this.router.url) {
          const url = new URL(this.router.url, window.location.origin);
          const path = url.pathname;
          this.currentPath = path;
        }
      });
    if (this.currentTabs.length === 1) this.autoCloseTab(); //如果tab獨立存在，自動關閉tab然後路由
    if (!tableId) {
      this.message.error(this.i18nService.translate('缺少tableId参数'));
      return;
    }

    if (rowId) {
      this.isEditMode.set(true);
      this.getPreUpdateData(tableId, rowId);
    } else {
      this.isEditMode.set(false);
      this.getPreAddData(tableId);
    }
  }

  private initForm(): void {
    this.form = this.fb.group({
      rowResult: ['', Validators.required],
      conditions: this.fb.array([])
    });
  }

  getPreAddData(tableId: string): void {
    this.loading.set(true);
    this.smsRuleConditionService
      .getPreAddData(tableId)
      .pipe(
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: response => {
          this.apiData.set(response);
          this.conDef.set(response.conDef || []);
          this.resultList.set(response.resultList || []);
          this.buildConditionsForm(response.conDef || []);
          this.cdr.detectChanges();
        },
        error: () => {
          this.message.error(this.i18nService.translate('加载数据失败'));
        }
      });
  }

  getPreUpdateData(tableId: string, rowId: string): void {
    this.loading.set(true);
    this.smsRuleConditionService
      .getPreUpdateData(tableId, rowId)
      .pipe(
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: response => {
          this.apiData.set(response);
          this.conDef.set(response.conDef || []);
          this.resultList.set(response.resultList || []);
          this.buildConditionsForm(response.conDef || [], response.cols);
          // Set rowResult value
          if (response.row) {
            this.form.patchValue({
              rowResult: response.row.rowResult
            });
          }

          this.cdr.detectChanges();
        },
        error: () => {
          this.message.error(this.i18nService.translate('加载数据失败'));
        }
      });
  }

  /**
   * 扫描 conDef 数组，识别 XXX1/XXX2 范围配对，构建合并后的 formItems + FormArray。
   */
  private buildConditionsForm(conDef: SelectorCondition[], cols?: Record<string, DataSelectorColumn>): void {
    const conditionsArray = this.form.get('conditions') as FormArray;
    conditionsArray.clear();

    const items: FormItem[] = [];
    const processed = new Set<number>(); // 已处理的 conDef index

    for (let i = 0; i < conDef.length; i++) {
      if (processed.has(i)) continue;

      const def = conDef[i];
      const name = def.name;
      const lastChar = name.charAt(name.length - 1);

      // 检查是否是范围对的 "1" 端
      if (lastChar === '1') {
        const baseName = name.substring(0, name.length - 1);
        const pairName = `${baseName}2`;
        const pairIndex = conDef.findIndex((d, j) => j > i && d.name === pairName);

        if (pairIndex !== -1) {
          // 找到配对，创建 range item
          processed.add(i);
          processed.add(pairIndex);

          const item: FormItem = {
            type: 'range',
            fromIndex: i,
            toIndex: pairIndex,
            label: this.resolveConditionLabel(def, baseName),
            baseName,
            dataType: def.type,
            required: def.need
          };
          items.push(item);

          // 构建 range FormGroup：{ fromValue, toValue }
          const fromVal = this.getColValue(conDef[i], cols);
          const toVal = this.getColValue(conDef[pairIndex], cols);
          const validators: ValidatorFn[] = [rangeValidator(def.type)];
          const group = this.fb.group(
            {
              fromValue: [fromVal, this.buildSingleValidators(def, false)],
              toValue: [toVal, this.buildSingleValidators(conDef[pairIndex], false)]
            },
            { validators }
          );
          conditionsArray.push(group);
          continue;
        }
      }

      // 非配对 / 配对的 "2" 端没有找到 "1" 端 → 普通 single 字段
      processed.add(i);
      const item: FormItem = {
        type: 'single',
        fromIndex: i,
        toIndex: -1,
        label: this.resolveConditionLabel(def, name),
        baseName: name,
        dataType: def.type,
        required: def.need
      };
      items.push(item);

      const singleGroup = this.fb.group({
        operator: [this.getColOperator(def, cols) || def.operators?.[0] || '', Validators.required],
        value: [this.getColValue(def, cols), this.buildSingleValidators(def, true)]
      });
      conditionsArray.push(singleGroup);
    }

    this.formItems.set(items);
  }

  /**
   * 语言切换后，仅刷新 label 文案，不改动用户已输入的表单值。
   */
  private refreshConditionLabels(): void {
    const defs = this.conDef();
    const items = this.formItems();
    if (!defs.length || !items.length) {
      return;
    }

    const nextItems = items.map(item => {
      const def = defs[item.fromIndex];
      if (!def) {
        return item;
      }

      return {
        ...item,
        label: this.resolveConditionLabel(def, item.baseName)
      };
    });

    this.formItems.set(nextItems);
  }

  /**
   * 条件标签优先级：国际化(columnName) > columnName > des > fallback
   */
  private resolveConditionLabel(def: SelectorCondition, fallback: string): string {
    const columnName = (def.columnName || '').trim();
    if (columnName) {
      const translated = this.i18nService.translate(columnName);
      if (translated && translated !== columnName) {
        return translated;
      }
      return columnName;
    }

    const des = (def.des || '').trim();
    if (des) {
      return des;
    }

    return fallback;
  }

  /** 从 cols 中取已保存的 columnValue */
  private getColValue(def: SelectorCondition, cols?: Record<string, DataSelectorColumn>): string {
    if (cols && def.columnName && cols[def.columnName]) {
      return cols[def.columnName].columnValue || '';
    }
    return '';
  }

  /** 从 cols 中取已保存的 columnOperator */
  private getColOperator(def: SelectorCondition, cols?: Record<string, DataSelectorColumn>): string {
    if (cols && def.columnName && cols[def.columnName]) {
      return cols[def.columnName].columnOperator || '';
    }
    return '';
  }

  private buildSingleValidators(def: SelectorCondition, respectRequired: boolean): Validators[] {
    const validators: Validators[] = [];

    if (respectRequired && def.need) {
      validators.push(Validators.required);
    }

    if (def.type === 'String' && def.singleLength) {
      validators.push(Validators.maxLength(parseInt(def.singleLength, 10)));
    }

    return validators;
  }

  get conditionsArray(): FormArray {
    return this.form.get('conditions') as FormArray;
  }

  /** 判断 formItems[index] 对应的 conDef 是否是 RISK_LEVEL（single 模式下特殊渲染） */
  isRiskLevelItem(index: number): boolean {
    const items = this.formItems();
    return items[index]?.type === 'single' && items[index]?.baseName === '风险等级';
  }

  /** 获取 formItems[index] 的操作符列表（single 模式） */
  getOperators(index: number): string[] {
    const items = this.formItems();
    if (items[index]?.type !== 'single') return [];
    const conDefList = this.conDef();
    return conDefList[items[index].fromIndex]?.operators || [];
  }

  onSubmit(): void {
    if (this.form.invalid) {
      // 标记所有字段为 dirty 以显示校验错误
      this.markAllAsDirty(this.form);
      this.message.error(this.i18nService.translate('请填写完整的表单信息'));
      return;
    }

    const apiData = this.apiData();
    if (!apiData) {
      this.message.error(this.i18nService.translate('没有数据'));
      return;
    }

    const formValue = this.form.value;
    // Build request payload according to new DataSelectorRowSaveRequest interface
    const conditionValues: Record<string, string> = {};
    const conditionOperators: Record<string, string> = {};

    // Process result - extract id from 'id,name' format if needed
    const resultList = this.resultList();
    const selectedResult = resultList.find((item: NzSafeAny) => {
      const itemKey = item.templateCode || item.contentTemplateId || item.key || item.id || item.value;
      return itemKey === formValue.rowResult;
    });

    let rowResult = formValue.rowResult;
    let rowResultName = '';

    if (rowResult) {
      resultList.find((item: NzSafeAny) => {
        const itemKey = item.templateCode || item.contentTemplateId || item.key || item.id || item.value;
        const itemName = item.contentTemplateName || item.templateName;
        if (itemKey === rowResult) rowResultName = itemName;
      });
    }

    // If resultList contains 'id,name' format, extract just the id
    if (selectedResult) {
      const idField = selectedResult.templateCode || selectedResult.contentTemplateId || selectedResult.key;
      if (idField && typeof idField === 'string' && idField.includes(',')) {
        rowResult = idField.split(',')[0];
      }
    }

    // Build conditionValues and conditionOperators from formItems
    const conditions = formValue.conditions || [];
    const items = this.formItems();
    const conDefList = this.conDef();

    items.forEach((item: FormItem, idx: number) => {
      const conditionData = conditions[idx];
      if (!conditionData) return;

      if (item.type === 'range') {
        // 范围对：拆回 XXX1 (>=) + XXX2 (<=)
        const fromDef = conDefList[item.fromIndex];
        const toDef = conDefList[item.toIndex];
        if (fromDef) {
          conditionValues[fromDef.name] = conditionData.fromValue || '';
          conditionOperators[fromDef.name] = '>=';
        }
        if (toDef) {
          conditionValues[toDef.name] = conditionData.toValue || '';
          conditionOperators[toDef.name] = '<=';
        }
      } else {
        // 普通 single 字段
        const def = conDefList[item.fromIndex];
        if (def) {
          conditionValues[def.name] = conditionData.value || '';
          conditionOperators[def.name] = conditionData.operator || '';
        }
      }
    });

    const requestPayload: DataSelectorRowSaveRequest = {
      token: apiData.token,
      tableId: apiData.table.tableId,
      obType: apiData.table.tableType,
      rowResult: rowResult,
      rowResultName: rowResultName,
      conditionValues,
      conditionOperators
    };

    this.loading.set(true);

    const submitObservable = this.isEditMode() ? this.smsRuleConditionService.updateRow(this.rowId(), requestPayload) : this.smsRuleConditionService.addRow(requestPayload);

    submitObservable
      .pipe(
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: () => {
          this.message.success(this.i18nService.translate(this.isEditMode() ? '更新成功' : '添加成功'));
          this.closeAndGoToB();
        },
        error: () => {
          this.message.error(this.i18nService.translate(this.isEditMode() ? '更新失败' : '添加失败'));
        }
      });
  }

  /** 递归标记所有控件为 dirty，触发校验显示 */
  private markAllAsDirty(control: AbstractControl): void {
    if (control instanceof FormGroup) {
      Object.values(control.controls).forEach(c => this.markAllAsDirty(c));
    } else if (control instanceof FormArray) {
      control.controls.forEach(c => this.markAllAsDirty(c));
    } else {
      control.markAsDirty();
      control.updateValueAndValidity();
    }
  }

  autoCloseTab(): void {
    this.tabService
      .getTabArray$()
      .pipe(take(1), takeUntilDestroyed(this.destroyRef))
      .subscribe(tabs => {
        const selfIndex = tabs.findIndex(tab => {
          const url = new URL(tab.path, window.location.origin);
          const path = url.pathname;
          return path === this.currentPath;
        });
        const selfTab = tabs[selfIndex];

        if (!selfTab) {
          console.warn('[closeAndGoToB] 找不到自身 tab，直接導航');
          this.navigateBack();
          return;
        }

        this.tabActionService.dispatch({
          action: 'RELOAD_DATA',
          payload: { sourceData: '來自 A 的資料' }
        });
        this.navigateBack();
        this.tabService.delTab(selfTab, selfIndex);
      });
  }
  closeAndGoToB(): void {
    const selfIndex = this.currentTabs.findIndex(tab => {
      const url = new URL(tab.path, window.location.origin);
      const path = url.pathname;
      return path === this.currentPath;
    });

    const selfTab = this.currentTabs[selfIndex];

    if (!selfTab) {
      this.navigateBack();
      return;
    }

    this.tabActionService.dispatch({
      action: 'RELOAD_DATA',
      payload: { sourceData: '來自 A 的資料' }
    });
    this.navigateBack();
    this.tabService.delTab(selfTab, selfIndex);
  }

  private navigateBack(): void {
    this.router.navigate(['..'], { relativeTo: this.route });
  }

  onCancel(): void {
    this.closeAndGoToB();
  }
}
