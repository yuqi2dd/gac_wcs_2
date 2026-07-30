/** 并行催收下拉候选项；队列项可带 assignMethod */
export type CollectionParallelOption = {
  value: string;
  label?: string | null;
  labelEn?: string | null;
  assignMethod?: string | null;
};

/** 任务详情并行催收弹窗候选项 */
export type CollectionParallelOptionsResponse = {
  taskId: string;
  caseId?: string | null;
  currentStages?: string | null;
  currentAssignee?: string | null;
  stages: CollectionParallelOption[];
  selectedStage?: string | null;
  categories: CollectionParallelOption[];
  selectedTaskCategoryId?: string | null;
  positions: CollectionParallelOption[];
  selectedPositionId?: string | null;
  users: CollectionParallelOption[];
};

/** 发起并行催收请求 */
export type CollectionParallelRequest = {
  stage?: string;
  targetTaskCategoryId: string;
  targetPositionId: string;
  targetUserId?: string;
  memo?: string;
};
