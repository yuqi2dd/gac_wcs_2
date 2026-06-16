import { Component, input, signal, effect, inject, ChangeDetectionStrategy, viewChild, TemplateRef, AfterViewInit, ChangeDetectorRef } from '@angular/core';

import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { DataTableComponent } from '@shared/components/data-table/data-table.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';

import { transactionDetailTableConfig, transactionListTableConfig } from './transaction-log-table.config';
import { TransactionLogService, TransactionLogItem } from './transaction-log.service';

@Component({
  selector: 'app-transaction-log',
  templateUrl: './transaction-log.component.html',
  styleUrls: ['./transaction-log.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzButtonModule, TranslatePipe, DataTableComponent, DataListComponent]
})
export class TransactionLogComponent implements AfterViewInit {
  private transactionLogService = inject(TransactionLogService);
  private cdr = inject(ChangeDetectorRef);

  caseId = input<string>('');
  accountId = input<string>('');
  taskId = input<string>('');

  // 表格配置
  readonly transactionDetailTableConfig = transactionDetailTableConfig;
  readonly transactionListTableConfig = transactionListTableConfig;

  // 模板引用
  refNoTpl = viewChild<TemplateRef<any>>('refNoTpl');

  // 交易流水列表（原始数据）
  private allTransactions = signal<TransactionLogItem[]>([]);

  // 交易流水列表（展示用）
  transactionList = signal<TransactionLogItem[]>([]);

  // 当前选中的交易详情
  transactionDetail = signal<TransactionLogItem | Record<string, never>>({});

  ngAfterViewInit(): void {
    // 在视图初始化后添加交易参考号列的自定义模板
    const refNoTemplate = this.refNoTpl();
    if (refNoTemplate && this.transactionListTableConfig.headers[0]) {
      this.transactionListTableConfig.headers[0].tdTemplate = refNoTemplate;
    }
    this.cdr.detectChanges();
  }

  constructor() {
    effect(() => {
      const caseId = this.caseId();
      if (caseId) {
        this.loadTransactionLog(caseId);
      }
    });
  }

  private loadTransactionLog(caseId: string): void {
    this.transactionLogService.getTransactionLog(caseId).subscribe({
      next: data => {
        if (data?.transactions) {
          this.allTransactions.set(data.transactions);
          this.transactionList.set(data.transactions);
          this.transactionListTableConfig.total = data.transactions.length;

          // 默认选中第一条交易
          if (data.transactions.length > 0) {
            this.transactionDetail.set(data.transactions[0]);
          }
        }
      },
      error: (error: unknown) => {
        console.error('加载交易流水数据失败:', error);
      }
    });
  }

  // 点击交易参考号，切换详情展示
  onTransactionClick(refNo: string): void {
    const transaction = this.allTransactions().find(t => t.transactionReferenceNumber === refNo);
    if (transaction) {
      this.transactionDetail.set(transaction);
    }
  }
}
