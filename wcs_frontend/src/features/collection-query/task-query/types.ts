export type TaskQueryOperator = '=' | 'like' | 'in' | '<=' | '>=';

export type TaskQueryRequest = {
  page?: number;
  size?: number;
  orderBy?: string;
  orderSort?: 'asc' | 'desc';
  phoneNbr?: string;
  phoneNbrOperator?: TaskQueryOperator;
  vehicleRegNbr?: string;
  vehicleRegNbrOperator?: TaskQueryOperator;
  businessPartnerName?: string;
  businessPartnerNameOperator?: TaskQueryOperator;
  businessPartnerNbr?: string;
  businessPartnerNbrOperator?: TaskQueryOperator;
  occupationDsc?: string;
  occupationDscOperator?: TaskQueryOperator;
  dealerNme?: string;
  dealerNmeOperator?: TaskQueryOperator;
  contractNo?: string;
  contractNoOperator?: TaskQueryOperator;
  taskCategoryId?: string;
  requestStatusCde?: string;
  etStatus?: string;
  restructureStatus?: string;
  ptpResult?: string;
  rentalTerms?: string;
  rentalTermsOperator?: TaskQueryOperator;
  financedAmt?: string;
  financedAmtOperator?: TaskQueryOperator;
  unPaidRentals?: string;
  unPaidRentalsOperator?: TaskQueryOperator;
  paymentDD?: string;
  paymentDDOperator?: TaskQueryOperator;
  overdueDD?: string;
  overdueDDOperator?: TaskQueryOperator;
  overdueDD1?: string;
  overdueDD1Operator?: TaskQueryOperator;
  regionCde?: string;
  stateNme?: string;
  stateNmeOperator?: TaskQueryOperator;
  cityNme?: string;
  cityNmeOperator?: TaskQueryOperator;
  absFlag?: string;
  signJurisdictionFlag?: string;
};

export type TaskQueryRow = {
  taskId: string;
  caseId?: string | null;
  contractId?: string | null;
  stateNme?: string | null;
  cityNme?: string | null;
  overdueDD?: string | null;
  businessPartnerName?: string | null;
  financedAmt?: string | null;
  odPricipalAmt?: string | null;
  residueTotalAmt?: string | null;
  dealerNme?: string | null;
  financialProductNme?: string | null;
  assetModelDsc?: string | null;
  cashDepositPct?: string | null;
  contractNo?: string | null;
  appointDate?: string | null;
  lastCollectionCode?: string | null;
  lastCollectionTime?: string | null;
  taskCategoryName?: string | null;
  ptpResult?: string | null;
  status?: string | null;
  occupationDsc?: string | null;
  repossStatus?: string | null;
  writeOffFlag?: string | null;
  outsourceFlag?: string | null;
  absFlag?: string | null;
  taskCategoryId?: string | null;
  assignType?: string | null;
};

export type TaskQueryResponse = {
  list: TaskQueryRow[];
  total: number;
  page: number;
  size: number;
};

export type TaskQueryOption = {
  value: string;
  label: string;
  labelEn?: string | null;
};

export type TaskQueryOptionsResponse = {
  options: Record<string, TaskQueryOption[]>;
};

export type TaskCustomerExportRequest = {
  contractNos: string[];
};

export type TaskParallelOptionsResponse = {
  stages: TaskQueryOption[];
  selectedStage?: string | null;
  categories: TaskQueryOption[];
  selectedTaskCategoryId?: string | null;
  positions: TaskQueryOption[];
  selectedPositionId?: string | null;
  users: TaskQueryOption[];
};

export type TaskParallelRequest = {
  taskIds: string[];
  stage: string;
  targetTaskCategoryId: string;
  targetPositionId: string;
  targetUserId?: string;
  memo?: string;
};

export type TaskParallelFailureRow = {
  contractNo?: string | null;
  cityNme?: string | null;
  currentTaskCategoryName?: string | null;
  reason?: string | null;
};

export type TaskParallelResponse = {
  successCount: number;
  failCount: number;
  failRows?: TaskParallelFailureRow[] | null;
};
