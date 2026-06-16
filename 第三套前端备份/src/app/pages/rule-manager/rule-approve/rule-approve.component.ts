import { AfterViewInit, ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableComponent } from '@shared/components/ant-table/ant-table.component';
import { CardTableWrapComponent } from '@shared/components/card-table-wrap/card-table-wrap.component';

import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';

import { ruleApproveTableConfig } from './rule-approve.config';
import { RuleApproveItem, RuleApproveListData, RuleApproveService } from './rule-approve.service';

@Component({
  selector: 'app-rule-approve',
  templateUrl: './rule-approve.component.html',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [TranslatePipe, CardTableWrapComponent, AntTableComponent]
})
export class RuleApproveComponent implements OnInit, AfterViewInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  tableConfig = ruleApproveTableConfig;
  dataList: RuleApproveItem[] = [];

  private message = inject(NzMessageService);
  private cdr = inject(ChangeDetectorRef);
  private i18nService = inject(I18nService);
  private ruleApproveService = inject(RuleApproveService);
  private router = inject(Router);

  ngOnInit(): void {
    this.loadData();
  }

  ngAfterViewInit(): void {
    const operationColumn = this.tableConfig.headers.find(h => h.field === 'operationTpl');
    if (operationColumn) {
      operationColumn.tdTemplate = this.operationTpl();
    }

    this.cdr.detectChanges();
  }

  private tableLoading(isLoading: boolean): void {
    this.tableConfig.loading = isLoading;
    this.dataList = [...this.dataList];
    this.cdr.detectChanges();
  }

  private loadData(): void {
    this.tableLoading(true);
    this.ruleApproveService
      .getRuleApproveList()
      .pipe(
        finalize(() => {
          this.tableLoading(false);
        })
      )
      .subscribe({
        next: resp => {
          const rules = this.getRuleList(resp);
          this.dataList = rules.map((item, index) => ({
            ...item,
            displaySeq: index + 1
          }));
          this.cdr.detectChanges();
        },
        error: () => {
          this.message.error(this.i18nService.translate('规则集信息加载失败'));
          this.dataList = [];
          this.cdr.detectChanges();
        }
      });
  }

  private getRuleList(resp: RuleApproveListData): RuleApproveItem[] {
    return Array.isArray(resp) ? resp : (resp.rules ?? []);
  }

  public approve(seq: number | string): void {
    this.router.navigate([`/default/rule-manager/rule-approve-detail`], {
      queryParams: {
        seq,
        ruleType: seq
      }
    });
  }
}
