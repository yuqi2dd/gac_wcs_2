export type MyCollectionTaskQueryRequest = {
  page?: number;
  size?: number;
};

export type MyCollectionTaskListItem = {
  taskId: string;
  taskCategoryId: string;
  taskCategoryName?: string | null;
  caseId?: string | null;
  contractId?: string | null;
  contractNo?: string | null;
  bpName?: string | null;
  overdueDD?: string | null;
  totalODAmt?: string | null;
  stateNme?: string | null;
  cityNme?: string | null;
  cityRegion?: string | null;
  entrustmentUser?: string | null;
  createTime?: string | null;
};

export type MyCollectionTaskQueryResponse = {
  list: MyCollectionTaskListItem[];
  total: number;
  page: number;
  size: number;
};
