import { Component, input, signal, effect, inject, ChangeDetectionStrategy, viewChild, TemplateRef, AfterViewInit, ChangeDetectorRef } from '@angular/core';

import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { DataTableComponent } from '@shared/components/data-table/data-table.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';

import { paymentDetailTableConfig, paymentListTableConfig } from './payment-log-table.config';
import { PaymentLogService, PaymentLogItem } from './payment-log.service';

@Component({
  selector: 'app-payment-log',
  templateUrl: './payment-log.component.html',
  styleUrls: ['./payment-log.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzButtonModule, TranslatePipe, DataTableComponent, DataListComponent]
})
export class PaymentLogComponent implements AfterViewInit {
  private paymentLogService = inject(PaymentLogService);
  private cdr = inject(ChangeDetectorRef);

  caseId = input<string>('');
  accountId = input<string>('');
  taskId = input<string>('');

  // 表格配置
  readonly paymentDetailTableConfig = paymentDetailTableConfig;
  readonly paymentListTableConfig = paymentListTableConfig;

  // 模板引用
  paymentDateTpl = viewChild<TemplateRef<any>>('paymentDateTpl');

  // 还款流水列表（原始数据）
  private allPayments = signal<PaymentLogItem[]>([]);

  // 还款流水列表（展示用）
  paymentList = signal<PaymentLogItem[]>([]);

  // 当前选中的还款流水详情
  paymentDetail = signal<PaymentLogItem | Record<string, never>>({});

  ngAfterViewInit(): void {
    // 在视图初始化后添加还款日期列的自定义模板
    const paymentDateTemplate = this.paymentDateTpl();
    if (paymentDateTemplate && this.paymentListTableConfig.headers[0]) {
      this.paymentListTableConfig.headers[0].tdTemplate = paymentDateTemplate;
    }
    this.cdr.detectChanges();
  }

  constructor() {
    effect(() => {
      const caseId = this.caseId();
      if (caseId) {
        this.loadPaymentLog(caseId);
      }
    });
  }

  private loadPaymentLog(caseId: string): void {
    this.paymentLogService.getPaymentLog(caseId).subscribe({
      next: data => {
        if (data?.payments) {
          this.allPayments.set(data.payments);
          this.paymentList.set(data.payments);
          this.paymentListTableConfig.total = data.payments.length;

          // 默认选中第一条还款流水
          if (data.payments.length > 0) {
            this.paymentDetail.set(data.payments[0]);
          }
        }
      },
      error: (error: unknown) => {
        console.error('加载还款流水数据失败:', error);
      }
    });
  }

  // 点击还款日期，切换详情展示
  onPaymentClick(index: number): void {
    const payment = this.allPayments()[index];
    if (payment) {
      this.paymentDetail.set(payment);
    }
  }
}
