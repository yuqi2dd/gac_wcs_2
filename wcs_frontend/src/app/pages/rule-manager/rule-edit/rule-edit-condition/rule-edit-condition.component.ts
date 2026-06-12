import { CommonModule } from '@angular/common';
import { Component, OnInit, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, AfterViewInit, input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';
import { TabService } from '@core/services/common/tab.service';
import { AntTableComponent } from '@shared/components/ant-table/ant-table.component';
import { CardTableWrapComponent } from '@shared/components/card-table-wrap/card-table-wrap.component';

import { NzBadgeModule } from 'ng-zorro-antd/badge';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzWaveModule } from 'ng-zorro-antd/core/wave';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { ruleEditConditionConfig } from './rule-edit-condition.config';
import { ApiResponse, ConditionDefinition, RulesEditConditionService } from './rule-edit-condition.service';

@Component({
  selector: 'app-rule-edit-condition',
  templateUrl: './rule-edit-condition.component.html',
  styleUrl: './rule-edit-condition.component.less',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    NzCardModule,
    FormsModule,
    TranslatePipe,
    NzFormModule,
    NzGridModule,
    NzInputModule,
    NzButtonModule,
    NzWaveModule,
    NzIconModule,
    CardTableWrapComponent,
    AntTableComponent,
    NzBadgeModule,
    NzDatePickerModule,
    NzSelectModule
  ]
})
export class ConditionListComponent implements OnInit, AfterViewInit {
  ruleType = input<string>('');
  ruleKey = input<string>('');
  tableName = input<string>('');

  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  ruleEditConditionConfig = ruleEditConditionConfig;
  dataList: Array<
    ConditionDefinition & {
      entityNote: string;
      paramTypeNote: string;
      unit: string;
    }
  > = [];

  private message = inject(NzMessageService);
  private cdr = inject(ChangeDetectorRef);
  private rulesEditConditionService = inject(RulesEditConditionService);
  private i18nService = inject(I18nService);
  private router = inject(Router);
  private tabService = inject(TabService);

  availableConditions: NzSafeAny[] = [];
  selectedNewCondition: NzSafeAny | null = null;

  // 触发表格变更检测
  tableChangeDectction(): void {
    // 改变引用触发变更检测。
    this.dataList = [...this.dataList];
    this.cdr.detectChanges();
  }

  tableLoading(isLoading: boolean): void {
    this.ruleEditConditionConfig.loading = isLoading;
    this.tableChangeDectction();
  }

  ngOnInit(): void {
    this.getDataList();
  }

  ngAfterViewInit(): void {
    const operationColumn = this.ruleEditConditionConfig.headers.find(f => f.field === 'operationTpl');
    if (operationColumn) {
      operationColumn.tdTemplate = this.operationTpl();
      this.cdr.detectChanges();
    }
  }

  getDataList(_e?: NzTableQueryParams): void {
    this.tableLoading(true);
    this.rulesEditConditionService
      .getRuleEditCondition(this.ruleType(), this.tableName())
      .pipe(
        finalize(() => {
          this.tableLoading(false);
        })
      )
      .subscribe({
        next: response => {
          this.processApiResponse(response);
          const flattenedOptions = (response.entities || []).flatMap(entity =>
            (entity.attrList || []).map(attr => ({
              optionKey: `${entity.note || ''} - ${attr.note || ''}`,
              optionValue: attr.attr
            }))
          );
          this.availableConditions = flattenedOptions;
          this.cdr.detectChanges();
        },
        error: () => {
          this.message.error(this.i18nService.translate('规则集信息加载失败'));
          this.dataList = [];
          this.cdr.detectChanges();
        }
      });
  }

  addCondition(): void {
    if (!this.selectedNewCondition) {
      this.message.info(this.i18nService.translate('请选择要添加的条件'));
      return;
    }

    const attrName = this.selectedNewCondition;

    const isDuplicate = this.dataList.some(item => item.key === attrName);
    if (isDuplicate) {
      this.message.warning(this.i18nService.translate('条件已存在'));
      return;
    }

    this.tableLoading(true);
    this.rulesEditConditionService
      .getRuleAddCondition(this.ruleType(), this.tableName(), attrName)
      .pipe(finalize(() => this.tableLoading(false)))
      .subscribe({
        next: response => {
          this.processApiResponse(response, this.i18nService.translate('添加成功'));
          this.selectedNewCondition = null;
        },
        error: () => this.message.error(this.i18nService.translate('添加失败'))
      });
  }

  delete(data: { key: string }): void {
    const conditionKey = data.key;
    if (!conditionKey) {
      this.message.error(this.i18nService.translate('规则集信息加载失败'));
      return;
    }

    this.tableLoading(true);
    this.rulesEditConditionService
      .getRuleDeleteCondition(this.ruleType(), this.tableName(), conditionKey)
      .pipe(finalize(() => this.tableLoading(false)))
      .subscribe({
        next: response => {
          this.processApiResponse(response, this.i18nService.translate('删除成功'));
        },
        error: () => this.message.error(this.i18nService.translate('删除失败'))
      });
  }

  moveUp(data: { key: string }): void {
    const conditionKey = data.key;
    this.tableLoading(true);
    this.rulesEditConditionService
      .getRuleConditionUp(this.ruleType(), this.tableName(), conditionKey)
      .pipe(finalize(() => this.tableLoading(false)))
      .subscribe({
        next: response => {
          this.processApiResponse(response, this.i18nService.translate('移动成功'));
        },
        error: () => this.message.error(this.i18nService.translate('移动失败'))
      });
  }

  moveDown(data: { key: string }): void {
    const conditionKey = data.key;
    this.tableLoading(true);
    this.rulesEditConditionService
      .getRuleConditionDown(this.ruleType(), this.tableName(), conditionKey)
      .pipe(finalize(() => this.tableLoading(false)))
      .subscribe({
        next: response => {
          this.processApiResponse(response, this.i18nService.translate('移动成功'));
        },
        error: () => this.message.error(this.i18nService.translate('移动失败'))
      });
  }
  toggleEdit(): void {
    const tableName = this.ruleKey();

    if (!tableName) {
      this.message.error(this.i18nService.translate('没有有效的表格名称'));
      return;
    }

    this.router.navigate([`/default/rule-manager/rule-edit-table`], {
      queryParams: {
        tableName: tableName,
        ruleType: this.ruleType(),
        ruleKey: tableName
      }
    });
  }

  backToRuleEditDetail(): void {
    const currentPath = this.router.url;
    const tabList = this.tabService.getTabArray();
    const currentIndex = this.tabService.findIndex(currentPath);
    const detailTab = tabList.find(tab => tab.path.includes('/default/rule-manager/rule-edit-detail'));

    if (currentIndex >= 0 && tabList.length > 1) {
      this.tabService.delTab(tabList[currentIndex], currentIndex);
    }

    if (detailTab?.path) {
      this.router.navigateByUrl(detailTab.path);
      return;
    }

    this.router.navigate(['/default/rule-manager/rule-edit-detail'], {
      queryParams: {
        ruleType: this.ruleType(),
        ruleKey: this.ruleKey()
      }
    });
  }

  private processApiResponse(response: ApiResponse, successMessage?: string): void {
    const processedData = (response.condDefs || []).map(item => ({
      ...item,
      entityNote: [item.attribute?.entity?.note, item.attribute?.note].filter(Boolean).join(' - '),
      paramTypeNote: item.attribute?.paramType?.note || '',
      unit: item.attribute?.unit || ''
    }));

    this.dataList = processedData;
    this.cdr.detectChanges();

    if (successMessage) {
      this.message.success(successMessage);
    }
  }
}
