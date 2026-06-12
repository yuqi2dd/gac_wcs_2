import { Component, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, AfterViewInit, input, signal, effect } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { DataTableComponent } from '@app/shared/components/data-table/data-table.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';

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

import { decisionTableConfig, ruleInfoConfig } from './rule-detail-view.config';
import { RulesDetailService, RuleInfoData, TableItem } from './rule-detail-view.service';

@Component({
  selector: 'app-rule-detail',
  templateUrl: './rule-detail-view.component.html',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzCardModule, FormsModule, TranslatePipe, NzFormModule, NzGridModule, NzInputModule, NzButtonModule, NzWaveModule, NzBadgeModule, NzDatePickerModule, DataTableComponent, DataListComponent]
})
export class RuleDetailComponent implements AfterViewInit {
  ruleType = input<string>('');

  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  ruleInfoConfig = ruleInfoConfig;
  decisionTableConfig = decisionTableConfig;

  ruleInfo = signal<RuleInfoData | null>(null);
  displayRuleInfo = {} as RuleInfoData;
  decTableData = signal<TableItem[]>([]);

  loading = signal<boolean>(false);
  private message = inject(NzMessageService);
  private cdr = inject(ChangeDetectorRef);
  private router = inject(Router);
  private RulesDetailService = inject(RulesDetailService);
  private i18nService = inject(I18nService);

  constructor() {
    effect(() => {
      const ruleType = this.ruleType();
      if (ruleType) {
        this.getDataList(ruleType);
      } else {
        this.ruleInfo.set(null);
        this.decTableData.set([]);
      }
    });
  }

  ngAfterViewInit(): void {
    const operationColumn = this.decisionTableConfig.headers.find(f => f.field === 'operation');
    if (operationColumn) {
      operationColumn.tdTemplate = this.operationTpl();
      this.cdr.detectChanges();
    }
  }

  getDataList(ruleType: string): void {
    this.loading.set(true);
    this.RulesDetailService.getRuleDetailView(ruleType)
      .pipe(
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: response => {
          const tables = response.tables || [];
          const processedTables = tables.map((item, index) => ({
            ...item,
            displaySeq: index + 1,
            tableName: item.key,
            ruleKey: response.ruleKey,
            ruleType: response.ruleType
          }));
          this.displayRuleInfo = response;
          this.ruleInfo.set(response);
          this.decTableData.set(processedTables);
        },
        error: () => {
          this.message.error(this.i18nService.translate('获取审批详情失败'));
          this.ruleInfo.set(null);
          this.decTableData.set([]);
        }
      });
  }
  /*查看*/
  handle(data: NzSafeAny): void {
    const tableName = data.tableName;
    if (tableName === null) {
      console.error('无法导航：seq 为空！', data);
      this.message.error(this.i18nService.translate('规则集信息加载失败'));
      return;
    }
    this.router.navigate([`/default/rule-manager/rule-table-view`], {
      queryParams: {
        tableName: tableName,
        ruleKey: data.ruleKey,
        ruleType: data.ruleType
      }
    });
  }
}
