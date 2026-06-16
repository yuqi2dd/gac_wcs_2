import { DatePipe, CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, AfterViewInit, input, signal, effect, computed, Input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { DataTableComponent } from '@app/shared/components/data-table/data-table.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';
import { TabService } from '@core/services/common/tab.service';

import { NzBadgeModule } from 'ng-zorro-antd/badge';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzWaveModule } from 'ng-zorro-antd/core/wave';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzSpinModule } from 'ng-zorro-antd/spin';

import { AttributeTableConfig, DecisionTableConfig, ConditionColumnConfig, RuleInfoConfig } from './rule-edit-detail.config';
import { RulesEditDetailService, RuleSetEditDetailResponse, RuleSetEditCreateTableRequest, RuleSetEditDeployApplyRequest } from './rule-edit-detail.service';
import { RuleTestScriptComponent } from '../rule-test-script/rule-test-script.component';

export enum RuleStatus {
  RULE_STATUS_UNMODIFIED = '未修改',
  RULE_STATUS_MODIFIED = '已修改',
  RULE_STATUS_DEPLOY = '待部署'
}

@Component({
  selector: 'app-rule-detail',
  templateUrl: './rule-edit-detail.component.html',
  styleUrls: ['./rule-edit-detail.component.less'],
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    FormsModule,
    TranslatePipe,
    NzCardModule,
    NzFormModule,
    NzGridModule,
    NzInputModule,
    NzButtonModule,
    NzWaveModule,
    NzBadgeModule,
    NzDatePickerModule,
    NzSelectModule,
    NzSpinModule,
    DataTableComponent,
    DataListComponent
  ],
  providers: [DatePipe]
})
export class RuleEditDetailComponent implements AfterViewInit {
  _onReuseInit(): void {
    const ruleType = this.ruleType();
    const ruleKey = this.ruleKey();
    if (ruleType && ruleKey) {
      this.getDataList(ruleType, ruleKey);
    }
  }

  ruleType = input<string>('');
  ruleKey = input<string>('');

  readonly operationTpl = viewChild<TemplateRef<NzSafeAny>>('operationTpl');

  RuleInfoConfig = RuleInfoConfig;
  ConditionColumnConfig = ConditionColumnConfig;
  AttributeTableConfig = AttributeTableConfig;
  DecisionTableConfig = DecisionTableConfig;

  loading = signal<boolean>(false);
  private apiResponse = signal<RuleSetEditDetailResponse | null>(null);
  ruleInfo = computed(() => this.apiResponse() ?? null);

  displayRuleInfo = {} as RuleSetEditDetailResponse;

  newTableNote: string = '';

  // --- new properties ---
  public RuleStatus = RuleStatus;
  @Input() status: RuleStatus = RuleStatus.RULE_STATUS_UNMODIFIED;
  public deployMethod: '0' | '1' = '0'; // 默认 '不指定时间'
  public deployDate: Date | null = null;

  attributeTableData = computed(() => {
    const info = this.ruleInfo();
    if (!info || !info.entities) return [];

    return info.entities.flatMap(entity =>
      entity.attrList.map((attr, attrIndex) => ({
        displaySeq: attrIndex + 1,
        Entity: entity.note ?? '',
        Attribute: attr.note ?? '',
        Type: attr.paramType?.note ?? '',
        Unit: attr.unit
      }))
    );
  });

  conditionColumnData = computed(() => {
    const info = this.ruleInfo();
    if (!info || !info.results) return [];

    return info.results.map((res, codindex) => ({
      displaySeq: codindex + 1,
      RuleResult: res.note ?? '',
      Script: res.script ?? '',
      ConditionUnit: res.unit ?? ''
    }));
  });

  decTableData = computed(() => {
    const info = this.ruleInfo();
    if (!info || !info.tables) return [];

    return info.tables.map(table => ({
      ...table,
      DecisionName: table.name,
      DecisionStatus: table.status,
      ruleKey: info.ruleKey,
      ruleType: info.ruleType
    }));
  });

  private message = inject(NzMessageService);
  private cdr = inject(ChangeDetectorRef);
  private router = inject(Router);
  private rulesEditDetailService = inject(RulesEditDetailService);
  private modal = inject(NzModalService);
  private i18nService = inject(I18nService);
  private datePipe = inject(DatePipe);
  private tabService = inject(TabService);

  constructor() {
    effect(() => {
      const ruleType = this.ruleType();
      const ruleKey = this.ruleKey();
      if (ruleType && ruleKey) {
        this.getDataList(ruleType, ruleKey);
      } else {
        this.apiResponse.set(null);
      }
    });

    effect(() => {
      const res = this.apiResponse();
      if (res && res.status) {
        this.status = res.status as RuleStatus;
      }
    });

    // operationTpl 在 loading 结束后才会渲染出来，这里用 effect 动态绑定，避免 NG0951
    effect(() => {
      const tpl = this.operationTpl();
      if (tpl) {
        this.bindOperationColumnTemplate(tpl);
      }
    });
  }

  ngAfterViewInit(): void {
    const tpl = this.operationTpl();
    if (tpl) {
      this.bindOperationColumnTemplate(tpl);
    }
  }

  private bindOperationColumnTemplate(tpl: TemplateRef<NzSafeAny>): void {
    const operationColumn = this.DecisionTableConfig.headers.find(f => f.field === 'operation');
    if (operationColumn) {
      operationColumn.tdTemplate = tpl;
      this.cdr.detectChanges();
    }
  }

  getDataList(ruleType: string, ruleKey: string): void {
    this.loading.set(true);
    this.rulesEditDetailService
      .getRuleEditDetail(ruleType, ruleKey)
      .pipe(
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: response => {
          this.apiResponse.set(response);
          this.displayRuleInfo = response;
        },
        error: () => {
          this.message.error(this.i18nService.translate('获取审批详情失败'));
          this.apiResponse.set(null);
        }
      });
  }

  testScript(_data: RuleSetEditDetailResponse): void {
    const ruleType = this.ruleType();
    if (!ruleType) {
      console.error('无法导航：ruleType 为空！');
      this.message.error(this.i18nService.translate('测试脚本失败'));
      return;
    }

    this.modal
      .create({
        nzTitle: this.i18nService.translate('测试脚本'),
        nzContent: RuleTestScriptComponent,
        nzData: {
          ruleType
        },
        nzWidth: '60%',
        nzFooter: null
      })
      .afterClose.subscribe(result => {
        if (result === 'success') {
          this.message.success(this.i18nService.translate('操作成功'));
        }
      });
  }
  condition(data: { key: string; ruleKey: string; ruleType: string }): void {
    const tableName = data.key;

    if (tableName === null || tableName === undefined) {
      console.error('无法导航：tableName 为空！', data);
      this.message.error(this.i18nService.translate('规则集信息加载失败'));
      return;
    }
    this.router.navigate([`/default/rule-manager/rule-edit-condition`], {
      queryParams: {
        tableName: tableName,
        ruleKey: tableName,
        ruleType: data.ruleType
      }
    });
  }
  delete(data: { key: string; ruleKey: string; ruleType: string }): void {
    this.rulesEditDetailService.getRuleEditDelete(data.ruleType, data.key).subscribe({
      next: () => {
        this.message.success(this.i18nService.translate('删除成功'));
        // 刷新当前页面数据
        this.getDataList(this.ruleType(), this.ruleKey());
      },
      error: () => {
        this.message.error(this.i18nService.translate('删除失败'));
      }
    });
  }
  rule(data: { key: string; ruleKey: string; ruleType: string }): void {
    const tableName = data.key;

    if (!tableName) {
      this.message.error(this.i18nService.translate('没有有效的表格名称'));
      return;
    }

    this.router.navigate([`/default/rule-manager/rule-edit-table`], {
      queryParams: {
        tableName: tableName,
        ruleType: data.ruleType,
        ruleKey: tableName
      }
    });
  }
  import(data: { key: string; ruleKey: string; ruleType: string }): void {
    const tableName = data.key;
    if (!tableName) {
      this.message.error(this.i18nService.translate('没有有效的表格名称'));
      return;
    }

    this.router.navigate(['/default/rule-manager/rule-import-file'], {
      queryParams: {
        ruleType: data.ruleType || this.ruleType(),
        tableName,
        ruleKey: this.ruleKey()
      }
    });
  }

  createTable(): void {
    if (!this.newTableNote.trim()) {
      this.message.error('请输入表名!');
      return;
    }

    const request: RuleSetEditCreateTableRequest = {
      ruleType: this.ruleType(),
      tableNote: this.newTableNote
    };

    this.rulesEditDetailService.createTable(request).subscribe({
      next: response => {
        this.apiResponse.set(response);
        this.displayRuleInfo = response;
        this.newTableNote = '';
        this.message.success(this.i18nService.translate('创建成功'));
      },
      error: () => {
        this.message.error(this.i18nService.translate('创建失败'));
      }
    });
  }

  /**
   * 取消修改
   */
  syn(): void {
    this.rulesEditDetailService.reset(this.ruleType()).subscribe({
      next: () => {
        this.message.success(this.i18nService.translate('操作成功'));
        this.closeCurrentPage();
      },
      error: err => {
        this.modal.error({
          nzTitle: this.i18nService.translate('操作失败'),
          nzContent: err?.message || this.i18nService.translate('操作失败')
        });
      }
    });
  }

  private closeCurrentPage(): void {
    const currentPath = this.router.url;
    const tabList = this.tabService.getTabArray();
    const currentIndex = this.tabService.findIndex(currentPath);

    if (currentIndex >= 0 && tabList.length > 1) {
      this.tabService.delTab(tabList[currentIndex], currentIndex);
      return;
    }

    this.router.navigate(['/default/rule-manager/rule-edit']);
  }

  /**
   * 申请部署
   */
  deployApply(): void {
    const request: RuleSetEditDeployApplyRequest = {
      ruleType: this.ruleType(),
      deployMethod: this.deployMethod,
      deployDate: this.deployMethod === '1' && this.deployDate ? this.datePipe.transform(this.deployDate, 'yyyy-MM-dd HH:mm:ss')! : undefined
    };

    this.rulesEditDetailService.deployApply(request).subscribe(() => {
      this.message.success('申请成功');
      this.getDataList(this.ruleType(), this.ruleKey());
    });
  }

  /**
   * 取消部署申请
   */
  cancelDeployApply(): void {
    this.rulesEditDetailService.cancelDeployApply(this.ruleType()).subscribe(() => {
      this.message.success('取消申请成功');
      this.getDataList(this.ruleType(), this.ruleKey());
    });
  }
}
