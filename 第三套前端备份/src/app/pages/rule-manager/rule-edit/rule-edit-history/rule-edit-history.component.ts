import { Component, OnInit, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, AfterViewInit, input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';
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
import { NzInputNumberModule } from 'ng-zorro-antd/input-number';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { ruleHistoryConfig } from './rule-edit-history.config';
import { RuleEditHistoryService, rulesItem } from './rule-edit-history.service';

@Component({
  selector: 'app-rule-edit-history',
  templateUrl: './rule-edit-history.component.html',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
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
    NzSelectModule,
    NzDatePickerModule,
    NzInputNumberModule
  ]
})
export class RuleEditHistoryComponent implements OnInit, AfterViewInit {
  ruleType = input<string>('');
  ruleKey = input<string>('');

  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  ruleHistoryConfig = ruleHistoryConfig;
  dataList = [] as rulesItem[];

  private message = inject(NzMessageService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);
  private rulesEditHistoryService = inject(RuleEditHistoryService);
  private i18nService = inject(I18nService);

  // 触发表格变更检测
  tableChangeDectction(): void {
    // 改变引用触发变更检测。
    this.dataList = [...this.dataList];
    this.cdr.detectChanges();
  }

  tableLoading(isLoading: boolean): void {
    this.ruleHistoryConfig.loading = isLoading;
    this.tableChangeDectction();
  }

  ngOnInit(): void {
    this.getDataList();
  }

  ngAfterViewInit(): void {
    const operationColumn = this.ruleHistoryConfig.headers.find(f => f.field === 'operationTpl');
    if (operationColumn) {
      operationColumn.tdTemplate = this.operationTpl();
      this.cdr.detectChanges();
    }
  }
  getDataList(e?: NzTableQueryParams): void {
    this.tableLoading(true);
    this.rulesEditHistoryService
      .getRuleEditHistory(this.ruleKey())
      .pipe(
        finalize(() => {
          this.tableLoading(false);
        })
      )
      .subscribe({
        next: data => {
          const processedData = (data.rules || []).map((item, index) => {
            return {
              ...item,
              displaySeq: index + 1
            };
          });
          this.dataList = processedData;
          this.cdr.detectChanges();
        },
        error: err => {
          this.message.error(this.i18nService.translate('规则集信息加载失败'));
          this.dataList = [];
          this.cdr.detectChanges();
        }
      });
  }

  edit(data: rulesItem): void {
    const ruleType = this.ruleType();
    const ruleKey = this.ruleKey();
    if (!ruleType) {
      console.error('无法导航：ruleType 为空！', data);
      this.message.error(this.i18nService.translate('规则集信息加载失败'));
      return;
    }
    this.router.navigate([`/default/rule-manager/rule-edit-detail`], {
      queryParams: {
        ruleType: ruleType,
        ruleKey: ruleKey
      }
    });
  }
}
