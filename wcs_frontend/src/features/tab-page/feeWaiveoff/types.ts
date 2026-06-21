export type FeeWaiveoffApproverOption = {
  userId: string;
  userName?: string | null;
  positionId: string;
  positionName?: string | null;
};

export type FeeWaiveoffChargeRow = {
  itemKey: string;
  chargeCode?: string | null;
  chargeTypeName?: string | null;
  chargeSeq?: number | null;
  chargeAmt?: string | null;
  waivedAmt?: string | null;
  settleAmt?: string | null;
  adjustedAmt?: string | null;
  availableAmt?: string | null;
  disabled: boolean;
  disabledReason?: string | null;
};

export type FeeWaiveoffOverdueRow = {
  itemKey: string;
  rentalId?: number | null;
  overdueSeq?: number | null;
  overdueAmt?: string | null;
  fromDate?: string | null;
  toDate?: string | null;
  waivedAmt?: string | null;
  availableAmt?: string | null;
  disabled: boolean;
  disabledReason?: string | null;
};

export type FeeWaiveoffRentalInterestRow = {
  itemKey: string;
  rentalId?: number | null;
  interestAmt?: string | null;
  availableAmt?: string | null;
  disabled: boolean;
  disabledReason?: string | null;
};

export type FeeWaiveoffWriteoffRow = {
  itemKey: string;
  waiveType: string;
  label?: string | null;
  availableAmt?: string | null;
  disabled: boolean;
  disabledReason?: string | null;
};

export type FeeWaiveoffHistoryItem = {
  waiveoffId: string;
  waiveType?: string | null;
  waiveTypeLabel?: string | null;
  waiveAmt?: string | null;
  waivePercent?: string | null;
  proposer?: string | null;
  createDate?: string | null;
  waiveRental?: string | null;
  chargeCode?: string | null;
  approveStatus?: string | null;
  syncStatus?: string | null;
  syncMessage?: string | null;
  canResync: boolean;
  canViewCancel: boolean;
  gobackUser?: string | null;
  gobackTime?: string | null;
};

export type FeeWaiveoffHistoryGroup = {
  procInstId: string;
  proposer?: string | null;
  totalWaiveAmt?: string | null;
  approvedWaiveAmt?: string | null;
  createTime?: string | null;
  status?: string | null;
  canCancel: boolean;
  items: FeeWaiveoffHistoryItem[];
};

export type FeeWaiveoffTabDto = {
  taskId: string;
  caseId: string;
  contractId: string;
  contractNo?: string | null;
  borrowerName?: string | null;
  writeoffCase: boolean;
  absCase: boolean;
  editable: boolean;
  approverOptions: FeeWaiveoffApproverOption[];
  pendingHandles: string[];
  sameDaySyncedHandles: string[];
  chargeReceivable: FeeWaiveoffChargeRow[];
  rentalOverdue: FeeWaiveoffOverdueRow[];
  repaymentPlan: FeeWaiveoffRentalInterestRow[];
  writeoffAmounts: FeeWaiveoffWriteoffRow[];
  historyGroups: FeeWaiveoffHistoryGroup[];
};

export type FeeWaiveoffApplyItem = {
  itemType: 'charge' | 'overdue' | 'rental' | 'writeoff';
  chargeCode?: string | null;
  chargeSeq?: number | null;
  rentalId?: number | null;
  overdueSeq?: number | null;
  fromDate?: string | null;
  toDate?: string | null;
  waiveType?: string | null;
  baseAmount: string;
  waiveAmount: string;
};

export type FeeWaiveoffApplyRequest = {
  taskId: string;
  caseId: string;
  contractId: string;
  approverUserId: string;
  approverPositionId: string;
  reason: string;
  confirmAbs?: boolean;
  items: FeeWaiveoffApplyItem[];
};

export type FeeWaiveoffCancelRequest = {
  procInstId: string;
  caseId: string;
  reason: string;
};

export type FeeWaiveoffCancelDetail = {
  waiveoffId: string;
  procInstId?: string | null;
  cancelUser?: string | null;
  cancelTime?: string | null;
  cancelReason?: string | null;
};
