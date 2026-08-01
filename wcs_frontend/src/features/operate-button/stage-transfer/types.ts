/** 转阶段申请：目标阶段或审批人选项 */
export type CollectionStageTransferOption = {
  value: string;
  label?: string | null;
};

/** 任务详情转阶段申请弹窗候选项（对齐旧 PreStageTransfer） */
export type CollectionStageTransferOptionsResponse = {
  taskId: string;
  caseId?: string | null;
  contractNo?: string | null;
  /** 展示用：案型中文/队列中文 */
  currentStageLabel?: string | null;
  /** 写入申请 CURRENT_STAGE 的案型中文 */
  currStage?: string | null;
  taskAssignee?: string | null;
  absFlag?: string | null;
  parentPositionId?: string | null;
  stageOptions: CollectionStageTransferOption[];
  approvers: CollectionStageTransferOption[];
};

/** 提交转阶段申请；expectedTo 含 PRE-WRTOFF（连字符） */
export type CollectionStageTransferRequest = {
  expectedTo: string;
  approver: string;
  comment?: string;
};
