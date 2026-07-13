/** 前端统一收敛的敏感字段类型，避免各页面继续扩散各自的遮罩口径。 */
export type SensitiveFieldType =
  | 'name'
  | 'idCard'
  | 'phone'
  | 'bankAccount'
  | 'address';

export type ApprovalStatus =
  | 'NONE'
  | 'PENDING'
  | 'APPROVED'
  | 'REJECTED'
  | 'APPROVED_NOT_STARTED'
  | 'APPROVED_EXPIRED'
  | 'APPROVED_VIEWING'
  | 'APPLY_FAILED'
  | string;

export type WhiteListResponse = {
  whiteList: boolean;
  result: string;
};

export type EnabledResponse = {
  open: boolean;
  result: string;
};

export type ApprovalStatusResponse = {
  status: ApprovalStatus;
  result: string;
  remainingSeconds?: number | null;
};

export type ApplyResponse = {
  success: boolean;
  result: string;
  message?: string | null;
};

export type StartViewingResponse = {
  success: boolean;
  result: string;
};

export type BatchDesensitizationResponse = {
  successCount: number;
  failCount: number;
  failMessages?: string[] | null;
};

export type DesensitizationMode =
  | 'unavailable'
  | 'direct'
  | 'pending'
  | 'approved'
  | 'viewing'
  | 'apply';

/** 详情页容器共享的脱敏状态，所有页签都只消费这一份合同维度状态。 */
export type ContractDesensitizationState = {
  contractNo?: string | null;
  loading: boolean;
  actionLoading: boolean;
  revealSensitive: boolean;
  mode: DesensitizationMode;
  remainingSeconds?: number;
  approvalStatus?: ApprovalStatusResponse;
  refresh: () => Promise<void>;
  runPrimaryAction: () => Promise<void>;
};
