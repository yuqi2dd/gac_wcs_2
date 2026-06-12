import { Component, OnInit, inject, signal, computed, viewChild, TemplateRef, ChangeDetectionStrategy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { I18nService } from '@core/services/common/i18n.service';
import { PageHeaderType } from '@shared/components/page-header/page-header.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzDescriptionsModule } from 'ng-zorro-antd/descriptions';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzTabsModule } from 'ng-zorro-antd/tabs';

import { CaseInfoComponent } from '../../case-tab/case-info/case-info.component';
import { CollectionHistoryComponent } from '../../case-tab/collection-history/collection-history.component';
import { CustomerInfoComponent } from '../../case-tab/customer-info/customer-info.component';
import { FeeWaiveOffComponent } from '../../case-tab/fee-waive-off/fee-waive-off.component';
import { TransactionLogComponent } from '../../case-tab/transaction-log/transaction-log.component';
import { RepaymentPlanComponent } from '../../case-tab/repayment-plan/repayment-plan.component';
import { PaymentLogComponent } from '../../case-tab/payment-log/payment-log.component';
import { OperateDrawerComponent } from '../../common/operate-drawer/operate-drawer.component';

@Component({
  selector: 'app-case-view',
  templateUrl: './case-view.component.html',
  styleUrls: ['./case-view.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    NzTabsModule,
    NzCardModule,
    NzDescriptionsModule,
    NzButtonModule,
    NzIconModule,
    CaseInfoComponent,
    CustomerInfoComponent,
    FeeWaiveOffComponent,
    CollectionHistoryComponent,
    TransactionLogComponent,
    RepaymentPlanComponent,
    PaymentLogComponent,
    OperateDrawerComponent,
    TranslatePipe
  ]
})
export class CaseViewComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private i18nService = inject(I18nService);

  // 使用 signal 管理状态
  accountId = signal<string>('');
  caseId = signal<string>('');
  taskId = signal<string>('');
  taskCategoryId = signal<string>('');
  selectedTabIndex = signal<number>(0);
  private accountOnlyMode = signal<boolean>(false);

  // 获取模板引用
  extraTemplate = viewChild<TemplateRef<any>>('extraTemplate');

  pageHeaderInfo = computed<Partial<PageHeaderType>>(() => ({
    title: `${this.i18nService.translate('案件详情')} - ${this.accountId()}`,
    extra: this.extraTemplate()
    //breadcrumb: ['催收查询', '案件查询', '案件详情']
  }));

  ngOnInit(): void {
    // 获取路由参数
    this.route.params.subscribe(params => {
      this.accountId.set(params['银行账号'] || '');
      this.caseId.set(params['caseId'] || '');
      this.taskId.set(params['taskId'] || '');
    });

    this.route.queryParams.subscribe(query => {
      const isAccountOnly = query['mode'] === 'account-only';
      this.accountOnlyMode.set(isAccountOnly);
    });
  }

  // 返回列表
  goBack(): void {
    if (this.accountOnlyMode()) {
      this.router.navigate(['/default/collection-query/account-query']);
      return;
    }
    this.router.navigate(['/default/collection-query/case-query']);
  }

  // Tab 切换事件
  onTabChange(index: number): void {
    this.selectedTabIndex.set(index);
  }
}
