export type ParallelRecordRecord = {
  caseId?: string | null;
  procInstId?: string | null;
  contractNo?: string | null;
  oldCasetype?: string | null;
  newCasetype?: string | null;
  newCategoryId?: string | null;
  newPositionId?: string | null;
  newUserId?: string | null;
  parallelUser?: string | null;
  parallelTime?: string | null;
  memo?: string | null;
  viewTaskId?: string | null;
  viewTaskCategoryId?: string | null;
  viewType?: string | null;
  viewable: boolean;
};

export type ParallelRecordFilters = {
  contractNo?: string;
};
