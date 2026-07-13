export type ApprovalStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

export type ApprovalAction = 'APPROVED' | 'REJECTED';

export type SensitiveInfoApprovalRecord = {
  id: string;
  userId?: string | null;
  userName?: string | null;
  contractNo?: string | null;
  customerName?: string | null;
  approvalStatus?: ApprovalStatus | string | null;
  approvalStatusLabel?: string | null;
  approverId?: string | null;
  approverName?: string | null;
  applyTime?: string | null;
  approvalTime?: string | null;
  approvalReason?: string | null;
  validStartTime?: string | null;
  validEndTime?: string | null;
};

export type SensitiveInfoApprovalPendingFilters = {
  applyUserId?: string;
  applyUserName?: string;
  contractNo?: string;
};

export type SensitiveInfoApprovalHistoryFilters = {
  applyUserName?: string;
  contractNo?: string;
  approvalStatus?: ApprovalStatus | '';
};

export type SensitiveInfoApprovalDecisionRequest = {
  approvalIds: string[];
  approvalAction: ApprovalAction;
  approvalReason?: string;
};

export type SensitiveInfoApprovalDecisionResult = {
  successCount: number;
  failCount: number;
  failMessages: string[];
};
