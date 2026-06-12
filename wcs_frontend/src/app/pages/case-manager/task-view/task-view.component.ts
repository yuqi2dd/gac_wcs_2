import { Component, OnInit, inject, signal, computed, viewChild, TemplateRef, ChangeDetectionStrategy, effect } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { TAB_CODE_TO_TAB_KEY, TaskManagerQueryStore, TaskViewTabKey } from '@app/pages/case-manager/task-manager-query/task-manager-query.store';
import { ActionCollectionApiService } from '@app/pages/common/action-drawer/action-collection-api.service';
import { I18nService } from '@core/services/common/i18n.service';
import { PageHeaderType } from '@shared/components/page-header/page-header.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzDescriptionsModule } from 'ng-zorro-antd/descriptions';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzTabsModule } from 'ng-zorro-antd/tabs';

import { AccountCardComponent } from '../../case-tab/account-card/account-card.component';
import { ApproveTrackingComponent } from '../../case-tab/approve-tracking/approve-tracking.component';
import { CaseInfoComponent } from '../../case-tab/case-info/case-info.component';
import { CaseTagViewComponent } from '../../case-tab/case-tag-view/case-tag-view.component';
import { CollectionHistoryComponent } from '../../case-tab/collection-history/collection-history.component';
import { CustomerInfoComponent } from '../../case-tab/customer-info/customer-info.component';
import { DDPaymentComponent } from '../../case-tab/dd-payment/dd-payment.component';
import { FeeWaiveOffComponent } from '../../case-tab/fee-waive-off/fee-waive-off.component';
import { PaymentLogComponent } from '../../case-tab/payment-log/payment-log.component';
import { RelatedCustomersComponent } from '../../case-tab/related-customers/related-customers.component';
import { RepaymentPlanComponent } from '../../case-tab/repayment-plan/repayment-plan.component';
import { TransactionLogComponent } from '../../case-tab/transaction-log/transaction-log.component';
import { ActionDrawerComponent } from '../../common/action-drawer/action-drawer.component';
import { OperateDrawerComponent } from '../../common/operate-drawer/operate-drawer.component';

interface TaskViewTabConfig {
  key: TaskViewTabKey;
  backendCode: string;
  title: string;
  defaultTitleKey: string;
}

@Component({
  selector: 'app-task-view',
  templateUrl: './task-view.component.html',
  styleUrls: ['./task-view.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    NzTabsModule,
    NzCardModule,
    NzDescriptionsModule,
    NzButtonModule,
    NzIconModule,
    CaseInfoComponent,
    CustomerInfoComponent,
    AccountCardComponent,
    FeeWaiveOffComponent,
    CollectionHistoryComponent,
    DDPaymentComponent,
    TransactionLogComponent,
    ApproveTrackingComponent,
    CaseTagViewComponent,
    RelatedCustomersComponent,
    RepaymentPlanComponent,
    PaymentLogComponent,
    OperateDrawerComponent,
    ActionDrawerComponent,
    TranslatePipe
  ]
})
export class TaskViewComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private i18nService = inject(I18nService);
  private actionCollectionApi = inject(ActionCollectionApiService);
  private taskManagerQueryStore = inject(TaskManagerQueryStore);

  // 使用 signal 管理状态
  accountId = signal<string>('');
  caseId = signal<string>('');
  taskId = signal<string>('');
  taskCategoryId = signal<string>('');
  selectedTabIndex = signal<number>(0);

  private readonly allTabs: TaskViewTabConfig[] = [
    { key: 'caseInfo', backendCode: 'tab_caseInfo', title: '案件信息', defaultTitleKey: '案件信息' },
    { key: 'customerInfo', backendCode: 'tab_customerInfo', title: '客户信息', defaultTitleKey: '客户信息' },
    { key: 'loanAccount', backendCode: 'tab_loanContractInfo', title: 'caseView.tab.loanAccount', defaultTitleKey: 'caseView.tab.loanAccount' },
    { key: 'accountCard', backendCode: 'tab_CustomerCard', title: '账户卡片', defaultTitleKey: '账户卡片' },
    { key: 'collectionHistory', backendCode: 'tab_collectionHistory', title: '催收历史', defaultTitleKey: '催收历史' },
    { key: 'ddPayment', backendCode: 'tab_Ddpayment', title: '扣款流水', defaultTitleKey: '扣款流水' },
    { key: 'paymentLog', backendCode: 'tab_paymentLog', title: '还款流水', defaultTitleKey: '还款流水' },
    { key: 'transactionLog', backendCode: 'tab_Transaction', title: '交易流水', defaultTitleKey: '交易流水' },
    { key: 'litigationInfo', backendCode: 'tab_litigaInfo', title: '诉讼信息', defaultTitleKey: '诉讼信息' },
    { key: 'approveTracking', backendCode: 'tab_approveInquery', title: '审批进度', defaultTitleKey: '审批进度' },
    { key: 'feeWaiveOff', backendCode: 'tab_feeWaiveoff', title: '费用减免', defaultTitleKey: '费用减免' },
    { key: 'writeOffProcess', backendCode: 'tab_WriteOffRepmentInfo', title: '核销后处理', defaultTitleKey: '核销后处理' },
    { key: 'reportOutsource', backendCode: 'tab_outsourcingInfo', title: '外包信息', defaultTitleKey: '外包信息' },
    { key: 'caseTag', backendCode: 'tab_CaseFlag', title: '案件标识', defaultTitleKey: '案件标识' },
    { key: 'relatedCustomers', backendCode: 'tab_CustomerAssociation', title: '关联客户信息', defaultTitleKey: '关联客户信息' },
    { key: 'repaymentPlan', backendCode: 'tab_repaymentPlan', title: '还款计划', defaultTitleKey: '还款计划' },
    { key: 'callRecords', backendCode: 'tab_callRecords', title: '通话记录', defaultTitleKey: '通话记录' }
  ];

  private readonly tabConfigByKey = new Map(this.allTabs.map(tab => [tab.key, tab] as const));

  visibleTabs = computed(() => {
    const locale = this.i18nService.locale();
    const backendTabs = this.taskManagerQueryStore.value()?.tabPageList ?? [];
    if (backendTabs.length === 0) {
      return this.allTabs;
    }

    const seen = new Set<TaskViewTabKey>();
    const resolvedTabs = backendTabs
      .map(item => {
        const key = TAB_CODE_TO_TAB_KEY[item.tabPageCode];
        if (!key || seen.has(key)) {
          return undefined;
        }
        seen.add(key);
        const baseTab = this.tabConfigByKey.get(key);
        if (!baseTab) {
          return undefined;
        }

        const backendTitle = locale === 'en-US' ? item.tabPageNameEn || item.tabPageName : item.tabPageName || item.tabPageNameEn;
        return {
          ...baseTab,
          title: backendTitle || baseTab.defaultTitleKey
        };
      })
      .filter((tab): tab is TaskViewTabConfig => !!tab);

    return resolvedTabs.length > 0 ? resolvedTabs : this.allTabs;
  });

  // 获取模板引用
  extraTemplate = viewChild<TemplateRef<unknown>>('extraTemplate');

  pageHeaderInfo = computed<Partial<PageHeaderType>>(() => ({
    title: `${this.i18nService.translate('任务详情')} - ${this.taskId()}`,
    extra: this.extraTemplate(),
    breadcrumb: ['案件管理', '任务处理', '任务详情']
  }));

  constructor() {
    // 权限过滤后，若 index 越界则回到第一个 tab
    effect(() => {
      const len = this.visibleTabs().length;
      if (len > 0 && this.selectedTabIndex() >= len) {
        this.selectedTabIndex.set(0);
      }
    });
  }

  ngOnInit(): void {
    // 获取路由参数
    this.route.params.subscribe(params => {
      this.accountId.set(params['银行账号'] || '');
      this.caseId.set(params['caseId'] || '');
      this.taskId.set(params['taskId'] || '');
      this.taskCategoryId.set(this.route.snapshot.queryParamMap.get('taskCategoryId') || '');

      // 优先使用列表页预取的 store 数据
      const prefetchedTaskId = this.taskManagerQueryStore.taskId();
      if (prefetchedTaskId) {
        this.taskId.set(prefetchedTaskId);
      }

      const prefetchedTaskCategoryId = this.taskManagerQueryStore.taskCategoryId();
      if (prefetchedTaskCategoryId) {
        this.taskCategoryId.set(prefetchedTaskCategoryId);
      }

      this.fetchTaskManagerQueryIfNeeded();
    });
  }

  private fetchTaskManagerQueryIfNeeded(): void {
    const caseId = this.caseId();
    if (!caseId) {
      return;
    }

    const cached = this.taskManagerQueryStore.value();
    if (cached?.caseId && cached.caseId === caseId) {
      const cachedTaskId = this.taskManagerQueryStore.taskId();
      if (cachedTaskId) {
        this.taskId.set(cachedTaskId);
      }
      return;
    }

    this.actionCollectionApi
      .queryTaskManager({
        caseId: caseId,
        taskId: this.taskId() || '',
        taskCategoryId: this.taskCategoryId() || '',
        rownum: '1',
        portfolioType: null,
        taskQueue: null,
        queryType: 'taskManagerQuery'
      })
      .pipe(finalize(() => {}))
      .subscribe({
        next: resp => {
          this.taskManagerQueryStore.set(resp);
          const resolvedTaskId = this.taskManagerQueryStore.taskId();
          if (resolvedTaskId) {
            this.taskId.set(resolvedTaskId);
          }
          const resolvedTaskCategoryId = this.taskManagerQueryStore.taskCategoryId();
          if (resolvedTaskCategoryId) {
            this.taskCategoryId.set(resolvedTaskCategoryId);
          }
        },
        error: () => {
          // 兜底：不阻断页面展示
        }
      });
  }

  // 返回列表
  goBack(): void {
    this.router.navigate(['/default/case-manager/my-collection-tasks']);
  }

  // Tab 切换事件
  onTabChange(index: number): void {
    this.selectedTabIndex.set(index);
  }
}
