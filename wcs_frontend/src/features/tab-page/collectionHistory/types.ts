export type CollectionHistoryFilter = {
  caseId: string;
  userIdKeyword?: string | null;
  actionCodeKeyword?: string | null;
  memoKeyword?: string | null;
  collectionDateFrom?: string | null;
  collectionDateTo?: string | null;
};

export type CollectionHistoryMemoDto = {
  memoContent?: string | null;
  userId?: string | null;
  userName?: string | null;
  createTime?: string | null;
};

export type CollectionHistoryTaskTraceRow = {
  userId?: string | null;
  actualHandler?: string | null;
  entrustmentUser?: string | null;
  taskCategoryId?: string | null;
  taskCategoryName?: string | null;
  positionName?: string | null;
  taskType?: string | null;
  createTime?: string | null;
  closedTime?: string | null;
};

export type CollectionHistoryActionCodeRow = {
  collectionUser?: string | null;
  collectionCodeName?: string | null;
  collectionCodeComment?: string | null;
  commitDate?: string | null;
};

export type CollectionHistoryRow = {
  collectionDate?: string | null;
  contactType?: string | null;
  contactPerson?: string | null;
  collectionCode?: string | null;
  collectionResult?: string | null;
  collectionCodeComment?: string | null;
  notifyTime?: string | null;
  commitAmount?: string | null;
  commitDate?: string | null;
  contractNo?: string | null;
  collectionUser?: string | null;
  collectionComment?: string | null;
};

export type CollectionHistoryTabDto = {
  filter: CollectionHistoryFilter;
  memo?: CollectionHistoryMemoDto | null;
  taskTraceVisible: boolean;
  taskTrace: CollectionHistoryTaskTraceRow[];
  actionCodes: CollectionHistoryActionCodeRow[];
  collectionHistory: CollectionHistoryRow[];
};

export type CollectionHistoryMemoSaveRequest = {
  caseId: string;
  memoContent: string;
};
