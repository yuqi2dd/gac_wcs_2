import { Component, input, signal, effect, inject, ChangeDetectionStrategy, viewChild, TemplateRef, AfterViewInit, ChangeDetectorRef } from '@angular/core';

import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { DataTableComponent } from '@shared/components/data-table/data-table.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';

import { accountDetailTableConfig, accountListTableConfig } from './loan-account-table.config';
import { LoanAccountService } from './loan-account.service';

@Component({
  selector: 'app-loan-account',
  templateUrl: './loan-account.component.html',
  styleUrls: ['./loan-account.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzButtonModule, TranslatePipe, DataTableComponent, DataListComponent]
})
export class LoanAccountComponent implements AfterViewInit {
  private loanAccountService = inject(LoanAccountService);
  private cdr = inject(ChangeDetectorRef);

  accountId = input<string>('');
  caseId = input<string>('');
  onlyCurrentAccount = input<boolean>(false);

  // 表格配置
  readonly accountDetailTableConfig = accountDetailTableConfig;
  readonly accountListTableConfig = accountListTableConfig;

  // 模板引用
  accountIdTpl = viewChild<TemplateRef<any>>('accountIdTpl');

  ngAfterViewInit(): void {
    // 在视图初始化后添加账户ID列的自定义模板
    const accountIdTemplate = this.accountIdTpl();
    if (accountIdTemplate && this.accountListTableConfig.headers[0]) {
      this.accountListTableConfig.headers[0].tdTemplate = accountIdTemplate;
    }
    this.cdr.detectChanges();
  }

  // 账户列表
  accountList = signal<any[]>([]);

  // 账户详细信息
  accountDetail = signal<any>({});

  constructor() {
    // 使用 effect 监听输入参数变化，自动加载数据
    effect(() => {
      const accountId = this.accountId();
      const caseId = this.caseId();
      const onlyCurrent = this.onlyCurrentAccount();

      if (accountId && caseId) {
        this.loadAccountList(accountId, caseId, onlyCurrent);
        this.loadAccountDetail(accountId, caseId);
      }
    });
  }

  // 加载账户列表
  private loadAccountList(accountId: string, caseId: string, onlyCurrentAccount: boolean): void {
    this.loanAccountService.getLoanAccountList(accountId, caseId).subscribe({
      next: data => {
        if (data?.outList) {
          const list = onlyCurrentAccount ? data.outList.filter(item => item.account_id === accountId) : data.outList;
          this.accountList.set(list);
        }
      },
      error: (error: any) => {
        console.error('加载贷款账户列表失败:', error);
      }
    });
  }

  // 加载账户详细信息
  private loadAccountDetail(accountId: string, caseId: string): void {
    this.loanAccountService.getLoanAccountDetail(accountId, caseId).subscribe({
      next: data => {
        if (data?.allList) {
          this.accountDetail.set({
            accountId: data.allList.account_id,
            loanId: data.allList.loan_id,
            accountNo: data.allList.account_no,
            custIdNbr: data.allList.cust_id_nbr,
            overdueDate: data.allList.overdue_date,
            overdueDays: data.allList.overdue_days,
            accountStatus: data.allList.account_status,
            accountCreateDate: data.allList.account_create_date,
            creditLimit: data.allList.credit_limit,
            creditStatus: data.allList.credit_status,
            inReason: data.allList.in_reason,
            inDate: data.allList.in_date,
            currency: data.allList.currency,
            loanAmount: data.allList.loan_amount,
            accountAmount: data.allList.account_amount,
            billDate: data.allList.bill_date,
            historyReducedAmt: data.allList.history_reduced_amt,
            principleOverdueAmt: data.allList.principle_overdue_amt,
            interestOverdueAmt: data.allList.interest_overdue_amt,
            overdueTotalAmt: data.allList.overdue_total_amt,
            remainingPrincipal: data.allList.remaining_principal,
            residualInterest: data.allList.residual_interest,
            totalRemainingAmount: data.allList.total_remaining_amount,
            overduePenaltyAmt: data.allList.overdue_penalty_amt,
            repaidPrincipal: data.allList.repaid_principal,
            interestPaid: data.allList.interest_paid,
            penaltyPaid: data.allList.penalty_paid,
            repaidAmount: data.allList.repaid_amount,
            etSettleFlag: data.allList.et_settle_flag,
            etSettleAmt: data.allList.et_settle_amt,
            numberPeriods: data.allList.number_periods,
            numberPeriodsed: data.allList.number_periodsed,
            numberOfRemainingPeriods: data.allList.number_of_remaining_periods,
            shouldPayTerms: data.allList.should_pay_terms,
            payment: data.allList.payment,
            lastPayAmt: data.allList.last_pay_amt,
            lastPayTime: data.allList.last_pay_time,
            custWithholdingCard: data.allList.cust_withholding_card,
            custWithholdingBank: data.allList.cust_withholding_bank,
            withholdAccount: data.allList.withhold_account,
            loanInstituteId: data.allList.loan_institute_id,
            isFirstRepaymentOverdue: data.allList.is_first_repayment_overdue,
            column4: data.allList.column4,
            column13: data.allList.column13,
            column19: data.allList.column19
          });
        }
      },
      error: (error: any) => {
        console.error('加载贷款账户信息失败:', error);
      }
    });
  }

  // 点击账户ID，加载该账户的详细信息
  onAccountClick(accountId: string): void {
    if (this.onlyCurrentAccount()) {
      return;
    }
    const account = this.accountList().find(acc => acc.account_id === accountId);
    if (account) {
      // 先用列表中的基础数据更新详情
      this.accountDetail.set({
        accountId: account.account_id,
        loanId: '',
        accountNo: '',
        custIdNbr: account.cust_id_nbr,
        overdueDate: account.overdue_date,
        overdueDays: account.OVERDUE_DAYS,
        accountStatus: '',
        accountCreateDate: '',
        creditLimit: 0,
        creditStatus: '',
        inReason: '',
        inDate: '',
        currency: '',
        loanAmount: 0,
        accountAmount: 0,
        billDate: '',
        historyReducedAmt: 0,
        principleOverdueAmt: 0,
        interestOverdueAmt: 0,
        overdueTotalAmt: account.overdue_total_amt,
        remainingPrincipal: 0,
        residualInterest: 0,
        totalRemainingAmount: 0,
        overduePenaltyAmt: 0,
        repaidPrincipal: 0,
        interestPaid: 0,
        penaltyPaid: 0,
        repaidAmount: 0,
        etSettleFlag: '',
        etSettleAmt: 0,
        numberPeriods: 0,
        numberPeriodsed: 0,
        numberOfRemainingPeriods: 0,
        shouldPayTerms: 0,
        payment: 0,
        lastPayAmt: 0,
        lastPayTime: '',
        custWithholdingCard: '',
        custWithholdingBank: '',
        withholdAccount: '',
        loanInstituteId: '',
        isFirstRepaymentOverdue: '',
        column4: account.column4,
        column13: 0,
        column19: 0
      });

      // 从后端加载完整的详细信息
      const caseId = this.caseId();
      if (accountId && caseId) {
        this.loadAccountDetailByAccountId(accountId, caseId);
      }
    }
  }

  // 根据账户ID加载详细信息
  private loadAccountDetailByAccountId(accountId: string, caseId: string): void {
    this.loanAccountService.getLoanAccountDetail(accountId, caseId).subscribe({
      next: data => {
        if (data?.allList && data.allList.account_id === accountId) {
          this.accountDetail.set({
            accountId: data.allList.account_id,
            loanId: data.allList.loan_id,
            accountNo: data.allList.account_no,
            custIdNbr: data.allList.cust_id_nbr,
            overdueDate: data.allList.overdue_date,
            overdueDays: data.allList.overdue_days,
            accountStatus: data.allList.account_status,
            accountCreateDate: data.allList.account_create_date,
            creditLimit: data.allList.credit_limit,
            creditStatus: data.allList.credit_status,
            inReason: data.allList.in_reason,
            inDate: data.allList.in_date,
            currency: data.allList.currency,
            loanAmount: data.allList.loan_amount,
            accountAmount: data.allList.account_amount,
            billDate: data.allList.bill_date,
            historyReducedAmt: data.allList.history_reduced_amt,
            principleOverdueAmt: data.allList.principle_overdue_amt,
            interestOverdueAmt: data.allList.interest_overdue_amt,
            overdueTotalAmt: data.allList.overdue_total_amt,
            remainingPrincipal: data.allList.remaining_principal,
            residualInterest: data.allList.residual_interest,
            totalRemainingAmount: data.allList.total_remaining_amount,
            overduePenaltyAmt: data.allList.overdue_penalty_amt,
            repaidPrincipal: data.allList.repaid_principal,
            interestPaid: data.allList.interest_paid,
            penaltyPaid: data.allList.penalty_paid,
            repaidAmount: data.allList.repaid_amount,
            etSettleFlag: data.allList.et_settle_flag,
            etSettleAmt: data.allList.et_settle_amt,
            numberPeriods: data.allList.number_periods,
            numberPeriodsed: data.allList.number_periodsed,
            numberOfRemainingPeriods: data.allList.number_of_remaining_periods,
            shouldPayTerms: data.allList.should_pay_terms,
            payment: data.allList.payment,
            lastPayAmt: data.allList.last_pay_amt,
            lastPayTime: data.allList.last_pay_time,
            custWithholdingCard: data.allList.cust_withholding_card,
            custWithholdingBank: data.allList.cust_withholding_bank,
            withholdAccount: data.allList.withhold_account,
            loanInstituteId: data.allList.loan_institute_id,
            isFirstRepaymentOverdue: data.allList.is_first_repayment_overdue,
            column4: data.allList.column4,
            column13: data.allList.column13,
            column19: data.allList.column19
          });
        }
      },
      error: (error: any) => {
        console.error('加载账户详细信息失败:', error);
      }
    });
  }
}
