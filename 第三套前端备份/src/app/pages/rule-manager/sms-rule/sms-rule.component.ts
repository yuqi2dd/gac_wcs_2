import { AfterViewInit, ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit, TemplateRef, effect, inject, viewChild } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableComponent } from '@shared/components/ant-table/ant-table.component';
import { CardTableWrapComponent } from '@shared/components/card-table-wrap/card-table-wrap.component';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';

import { smsRuleTableConfig } from './sms-rule.config';
import { SmsRuleItem, SmsRuleService } from './sms-rule.service';
import { TabActionService } from '@app/core/services/common/tab-action.service';

/**
 * 将范围对 XXX1/XXX2 的 columnValue 合并为 "from ~ to" 格式显示。
 * 例如：cols['逾期天数(起)'].columnValue = '1', cols['逾期天数(止)'].columnValue = '30' → "1 ~ 30"
 */
function formatRange(cols: Record<string, any>, key1: string, key2: string): string {
  const from = cols[key1]?.columnValue ?? '';
  const to = cols[key2]?.columnValue ?? '';
  if (from && to) return `${from} ~ ${to}`;
  if (from) return `>= ${from}`;
  if (to) return `<= ${to}`;
  return '';
}

@Component({
  selector: 'app-sms-rule',
  templateUrl: './sms-rule.component.html',
  styleUrl: './sms-rule.component.less',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [TranslatePipe, CardTableWrapComponent, AntTableComponent, NzButtonModule]
})
export class SmsRuleComponent implements OnInit, AfterViewInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly resultTpl = viewChild.required<TemplateRef<NzSafeAny>>('resultTpl');

  tableConfig = smsRuleTableConfig;
  dataList: SmsRuleItem[] = [];

  protected titleI18nKey = '短信规则表';

  private message = inject(NzMessageService);
  private cdr = inject(ChangeDetectorRef);
  private i18nService = inject(I18nService);
  private smsRuleService = inject(SmsRuleService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private modal = inject(NzModalService);
  private tabActionService = inject(TabActionService);
  private tableId: string = '';
  constructor() {
    effect(() => {
      const action = this.tabActionService.pendingAction();
      if (!action) return;
      if (action.action === 'RELOAD_DATA') this.loadData();
      this.tabActionService.clear();
    });
  }
  ngOnInit(): void {
    this.route.data.subscribe(data => {
      this.tableId = data['tableId'] || '';
      this.titleI18nKey = data['titleI18nKey'] || '短信规则表';
      this.loadData();
    });
  }

  ngAfterViewInit(): void {
    const operationColumn = this.tableConfig.headers.find(h => h.field === 'operationTpl');
    if (operationColumn) {
      operationColumn.tdTemplate = this.operationTpl();
    }

    const resultColumn = this.tableConfig.headers.find(h => h.field === 'resultTpl');
    if (resultColumn) {
      resultColumn.tdTemplate = this.resultTpl();
    }

    this.cdr.detectChanges();
  }

  private tableLoading(isLoading: boolean): void {
    this.tableConfig.loading = isLoading;
    this.dataList = [...this.dataList];
    this.cdr.detectChanges();
  }

  private loadData(): void {
    if (!this.tableId) {
      return;
    }
    this.tableLoading(true);
    this.smsRuleService
      .getSmsRuleList(this.tableId)
      .pipe(
        finalize(() => {
          this.tableLoading(false);
        })
      )
      .subscribe({
        next: resp => {
          const rowDataList = resp.rows ?? [];
          this.dataList = rowDataList.map((item: NzSafeAny, index: number) => {
            const cols = item.cols ?? {};
            return {
              rowId: item.row?.rowId ?? '',
              resultKey: item.row?.rowResult ?? '',
              resultName: item.row?.rowResultName ?? '',
              riskLevel: cols['风险等级']?.columnValue ?? '',
              overdueDays: formatRange(cols, '逾期天数(起)', '逾期天数(止)'),
              sensitiveCustomerFlag: cols['CLIENT_GROUP_CODE']?.columnValue ?? '',
              nationality: cols['NATIONALITY']?.columnValue ?? '',
              cardType: cols['CARD_TYPE']?.columnValue ?? '',
              applicationScore: formatRange(cols, 'APPLICATION_SCORE1', 'APPLICATION_SCORE2'),
              behaviorScore: formatRange(cols, 'BEHAVIOR_SCORE1', 'BEHAVIOR_SCORE2'),
              balanceAmount: formatRange(cols, 'TOTAL_OD_AMT1', 'TOTAL_OD_AMT2'),
              displaySeq: index + 1
            };
          });
          this.cdr.detectChanges();
        },
        error: () => {
          this.message.error(this.i18nService.translate('短信规则加载失败'));
          this.dataList = [];
          this.cdr.detectChanges();
        }
      });
  }
  public add(): void {
    this.router.navigate(['condition'], { relativeTo: this.route });
  }

  public edit(data: NzSafeAny): void {
    if (data && data.rowId) {
      this.router.navigate(['condition'], {
        relativeTo: this.route,
        queryParams: { rowId: data.rowId }
      });
    }
  }

  public delete(data: NzSafeAny): void {
    if (!data || !data.rowId) {
      return;
    }

    this.modal.confirm({
      nzTitle: this.i18nService.translate('确认删除'),
      nzContent: this.i18nService.translate('确定要删除这条短信规则吗？'),
      nzOkText: this.i18nService.translate('确认'),
      nzCancelText: this.i18nService.translate('取消'),
      nzOnOk: () => {
        return new Promise<void>(resolve => {
          this.smsRuleService.deleteRow(data.rowId).subscribe({
            next: () => {
              this.message.success(this.i18nService.translate('删除成功'));
              this.loadData();
              resolve();
            },
            error: () => {
              this.message.error(this.i18nService.translate('删除失败'));
              resolve();
            }
          });
        });
      }
    });
  }
}
