export type CollectionHistoryRuntimeParams = {
  caseId?: string | null;
  taskId?: string | null;
  taskCategoryId?: string | null;
  contractNo?: string | null;
  isCaseView?: string | null;
  userid?: string;
  actionCode?: string;
  memo?: string;
  collectionDate1?: string;
  collectionDate2?: string;
};

export type CollectionHistoryRuntime = {
  caseId?: string | null;
  taskId?: string | null;
  taskCategoryId?: string | null;
  contractNo?: string | null;
  isCaseView?: string | null;
  userid?: string | null;
  actionCode?: string | null;
  memo?: string | null;
  collectionDate1?: string | null;
  collectionDate2?: string | null;
};

export type CollectionHistoryMemo = {
  memoId?: string | null;
  memoContent?: string | null;
  userId?: string | null;
  createTime?: string | null;
};

export type CollectionHistoryActionCode = {
  collectionUser?: string | null;
  collectionCodeName?: string | null;
  collectionCodeComment?: string | null;
  commitDate?: string | null;
};

export type CollectionHistoryItem = {
  collectionId?: string | null;
  createDatetime?: string | null;
  contactType?: string | null;
  contactPersonCode?: string | null;
  contactPersonName?: string | null;
  collectionCodeName?: string | null;
  collectionResultCode?: string | null;
  collectionResultLabel?: string | null;
  collectionCodeComment?: string | null;
  notifyTime?: string | null;
  commitAmount?: string | null;
  commitDate?: string | null;
  contractNo?: string | null;
  collectionUser?: string | null;
  collectionComment?: string | null;
};

export type CollectionHistoryTaskTrace = {
  userId?: string | null;
  handler?: string | null;
  entrustmentUser?: string | null;
  taskCategoryId?: string | null;
  taskCategoryName?: string | null;
  positionName?: string | null;
  createType?: string | null;
  createTypeLabel?: string | null;
  createTime?: string | null;
  closedTime?: string | null;
  followUpPs?: string | null;
};

export type CollectionHistoryDetail = {
  runtime?: CollectionHistoryRuntime | null;
  memo?: CollectionHistoryMemo | null;
  actionCodeHistory: CollectionHistoryActionCode[];
  collectionHistory: CollectionHistoryItem[];
  taskTrace: CollectionHistoryTaskTrace[];
  canViewOperator: boolean;
};
