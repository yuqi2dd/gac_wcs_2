import { Injectable, computed, signal } from '@angular/core';

import type { TaskManagerQueryResponse } from '@app/pages/common/action-drawer/action-collection-api.service';

export type OperateDrawerButtonKey = 'sms' | 'fieldVisit' | 'stageTransfer' | 'taskQueueTransfer' | 'parallelApply' | 'caseTag' | 'customerInfo' | 'etApply';

export type TaskViewTabKey =
  | 'caseInfo'
  | 'customerInfo'
  | 'loanAccount'
  | 'accountCard'
  | 'collectionHistory'
  | 'ddPayment'
  | 'transactionLog'
  | 'litigationInfo'
  | 'approveTracking'
  | 'feeWaiveOff'
  | 'writeOffProcess'
  | 'reportOutsource'
  | 'caseTag'
  | 'relatedCustomers'
  | 'repaymentPlan'
  | 'paymentLog'
  | 'callRecords';

export const OPERATE_CODE_TO_BUTTON_KEY: Record<string, OperateDrawerButtonKey | undefined> = {
  SMS: 'sms',
  OUTBOUND: 'fieldVisit',
  STAG_TRANS: 'stageTransfer',
  TRANS: 'taskQueueTransfer',
  ASSIST: 'parallelApply',
  FLAG: 'caseTag',
  CUST_INFO: 'customerInfo',
  SETTLE: 'etApply'
};

export const TAB_CODE_TO_TAB_KEY: Record<string, TaskViewTabKey | undefined> = {
  tab_caseInfo: 'caseInfo',
  tab_customerInfo: 'customerInfo',
  tab_loanContractInfo: 'loanAccount',
  tab_CustomerCard: 'accountCard',
  tab_collectionHistory: 'collectionHistory',
  tab_Ddpayment: 'ddPayment',
  tab_Transaction: 'transactionLog',
  tab_litigaInfo: 'litigationInfo',
  tab_approveInquery: 'approveTracking',
  tab_feeWaiveoff: 'feeWaiveOff',
  tab_WriteOffRepmentInfo: 'writeOffProcess',
  tab_outsourcingInfo: 'reportOutsource',
  tab_CaseFlag: 'caseTag',
  tab_CustomerAssociation: 'relatedCustomers',
  tab_repaymentPlan: 'repaymentPlan',
  tab_paymentLog: 'paymentLog',
  tab_callRecords: 'callRecords'
};

@Injectable({
  providedIn: 'root'
})
export class TaskManagerQueryStore {
  private readonly response = signal<TaskManagerQueryResponse | null>(null);

  readonly value = computed(() => this.response());

  readonly caseId = computed(() => this.response()?.caseId ?? '');
  readonly taskId = computed(() => this.response()?.task?.taskId ?? this.response()?.taskId ?? '');
  readonly taskCategoryId = computed(() => this.response()?.taskCategoryId ?? this.response()?.task?.taskCategoryId ?? '');

  readonly allowedOperateCodes = computed(() => new Set((this.response()?.operateList ?? []).map(x => x.operateCode).filter(Boolean)));
  readonly allowedTabCodes = computed(() => new Set((this.response()?.tabPageList ?? []).map(x => x.tabPageCode).filter(Boolean)));

  set(resp: TaskManagerQueryResponse): void {
    this.response.set(resp);
  }

  clear(): void {
    this.response.set(null);
  }
}
