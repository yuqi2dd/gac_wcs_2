import { Component, input, signal, effect, inject, ChangeDetectionStrategy, viewChild, TemplateRef, AfterViewInit, ChangeDetectorRef } from '@angular/core';

import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { DataTableComponent } from '@shared/components/data-table/data-table.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';

import { repaymentDetailTableConfig, repaymentListTableConfig } from './repayment-plan.config';
import { RepaymentPlanService, RepaymentPlanItem } from './repayment-plan.service';

@Component({
  selector: 'app-repayment-plan',
  templateUrl: './repayment-plan.component.html',
  styleUrls: ['./repayment-plan.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzButtonModule, TranslatePipe, DataTableComponent, DataListComponent]
})
export class RepaymentPlanComponent implements AfterViewInit {
  private repaymentPlanService = inject(RepaymentPlanService);
  private cdr = inject(ChangeDetectorRef);

  caseId = input<string>('');
  accountId = input<string>('');
  taskId = input<string>('');

  // 表格配置
  readonly repaymentDetailTableConfig = repaymentDetailTableConfig;
  readonly repaymentListTableConfig = repaymentListTableConfig;

  // 模板引用
  periodTpl = viewChild<TemplateRef<any>>('periodTpl');

  // 还款计划列表（原始数据）
  private allPlans = signal<RepaymentPlanItem[]>([]);

  // 还款计划列表（展示用）
  planList = signal<RepaymentPlanItem[]>([]);

  // 当前选中的还款计划详情
  planDetail = signal<RepaymentPlanItem | Record<string, never>>({});

  ngAfterViewInit(): void {
    // 在视图初始化后添加期数列的自定义模板
    const periodTemplate = this.periodTpl();
    if (periodTemplate && this.repaymentListTableConfig.headers[0]) {
      this.repaymentListTableConfig.headers[0].tdTemplate = periodTemplate;
    }
    this.cdr.detectChanges();
  }

  constructor() {
    effect(() => {
      const caseId = this.caseId();
      if (caseId) {
        this.loadRepaymentPlan(caseId);
      }
    });
  }

  private loadRepaymentPlan(caseId: string): void {
    this.repaymentPlanService.getRepaymentPlan(caseId).subscribe({
      next: data => {
        if (data?.plans) {
          this.allPlans.set(data.plans);
          this.planList.set(data.plans);
          this.repaymentListTableConfig.total = data.plans.length;

          // 默认选中第一条
          if (data.plans.length > 0) {
            this.planDetail.set(data.plans[0]);
          }
        }
      },
      error: (error: unknown) => {
        console.error('加载还款计划数据失败:', error);
      }
    });
  }

  // 点击期数，切换详情展示
  onPeriodClick(period: number, accountId: string): void {
    const plan = this.allPlans().find(p => p.repaymentPeriod === period && p.accountId === accountId);
    if (plan) {
      this.planDetail.set(plan);
    }
  }
}
