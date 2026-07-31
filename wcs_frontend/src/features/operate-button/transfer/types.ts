/** 任务转发下拉候选项；队列项可带 assignMethod */
export type CollectionTaskTransferOption = {
  value: string;
  label?: string | null;
  labelEn?: string | null;
  /** 仅任务队列：USER 需选人，GROUP 可不选 */
  assignMethod?: string | null;
};

/** 任务详情转发弹窗候选项 */
export type CollectionTaskTransferOptionsResponse = {
  taskId: string;
  currentTaskCategoryId?: string | null;
  selectedTaskCategoryId?: string | null;
  selectedPositionId?: string | null;
  /** 源任务 LAST_UPDATE_TIME，提交时带回做乐观锁 */
  lastUpdateTime?: string | null;
  taskCategories: CollectionTaskTransferOption[];
  positions: CollectionTaskTransferOption[];
  users: CollectionTaskTransferOption[];
};

/** 发起任务转发请求 */
export type CollectionTaskTransferRequest = {
  taskId: string;
  targetTaskCategoryId: string;
  targetPositionId: string;
  targetUserId?: string;
  lastUpdateTime?: string;
};
