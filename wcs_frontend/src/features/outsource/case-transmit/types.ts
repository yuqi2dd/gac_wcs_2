/** 外包案件转派查询条件 */
export type CaseTransmitFilters = {
  agentId?: string;
  agentIdOp?: string;
  taskCategoryId?: string;
  taskCategoryIdOp?: string;
  dueDate1?: string;
  dueDate1Op?: string;
  dueDate2?: string;
  dueDate2Op?: string;
  caseId?: string;
  caseIdOp?: string;
  vehicleRegNbr?: string;
  vehicleRegNbrOp?: string;
  bpName?: string;
  bpNameOp?: string;
  contractNo?: string;
  contractNoOp?: string;
  cityNme?: string;
  cityNmeOp?: string;
  stateNme?: string;
  stateNmeOp?: string;
  regionCde?: string;
  regionCdeOp?: string;
  orderBy?: string;
  orderSort?: string;
};

/** 列表行 */
export type CaseTransmitRecord = {
  taskId: string;
  caseId?: string | null;
  regionName?: string | null;
  cityName?: string | null;
  stateName?: string | null;
  businessPartnerName?: string | null;
  contractNo?: string | null;
  overdueDays?: number | null;
  totalOdAmt?: number | null;
  agentName?: string | null;
  hand?: string | null;
  placDate?: string | null;
  dueDate?: string | null;
  placAmount?: number | null;
  taskCategoryName?: string | null;
};

export type CaseTransmitOption = {
  value: string;
  label: string;
};

/** 页面初始化选项 */
export type CaseTransmitOptions = {
  userId: string;
  positionId: string;
  excludedRegionCodes: string[];
  agents: CaseTransmitOption[];
  taskCategories: CaseTransmitOption[];
  regions: CaseTransmitOption[];
  transmitTaskTypes: CaseTransmitOption[];
  transmitAgents: CaseTransmitOption[];
};

export type CaseTransmitBatchRequest = {
  taskIds?: string[];
  selectScope: 'PAGE' | 'ALL';
  filters?: CaseTransmitFilters;
  taskTypeId: string;
  agentPosition: string;
};

export type CaseTransmitCheckResponse = {
  passed: boolean;
  message: string;
};

export type CaseTransmitResult = {
  transmitCount: number;
};
