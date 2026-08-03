/** 外包延案页面类型定义 */

export type CaseDeferOption = {
  value: string;
  label: string;
};

export type CaseDeferOperator = '=' | 'like' | 'in' | '<=' | '>=';

export type CaseDeferOptionsResponse = {
  userId: string;
  positionId: string;
  excludedRegionCodes: string[];
  options: Record<string, CaseDeferOption[]>;
};

export type CaseDeferQueryRequest = {
  page?: number;
  size?: number;
  agentId?: string;
  taskCategoryId?: string;
  dueDate1?: string;
  dueDate1Operator?: CaseDeferOperator;
  dueDate2?: string;
  dueDate2Operator?: CaseDeferOperator;
  caseId?: string;
  vehicleRegNbr?: string;
  vehicleRegNbrOperator?: CaseDeferOperator;
  businessPartnerName?: string;
  businessPartnerNameOperator?: CaseDeferOperator;
  contractNo?: string;
  contractNoOperator?: CaseDeferOperator;
  cityNme?: string;
  cityNmeOperator?: CaseDeferOperator;
  stateNme?: string;
  stateNmeOperator?: CaseDeferOperator;
  regionCde?: string;
  orderBy?: string;
  orderSort?: 'asc' | 'desc';
};

export type CaseDeferRow = {
  taskId?: string;
  caseId: string;
  regionName?: string;
  cityNme?: string;
  stateNme?: string;
  businessPartnerName?: string;
  contractNo?: string;
  overdueDD?: string;
  totalOdAmt?: string;
  agentName?: string;
  hand?: string;
  placDate?: string;
  dueDate?: string;
  placAmount?: string;
  taskCategoryName?: string;
  onWay?: boolean;
};

export type CaseDeferQueryResponse = {
  list: CaseDeferRow[];
  total: number;
  page: number;
  size: number;
};

export type CaseDeferSelectionRequest = {
  selectMode: 'selected' | 'all';
  caseIds?: string[];
  prolongDate: string;
  query?: CaseDeferQueryRequest;
};

export type CaseDeferCheckResponse = {
  passed: boolean;
  message: string;
};

export type CaseDeferPreApplyResponse = {
  prolongDate: string;
  caseIds: string[];
  approvers: CaseDeferOption[];
};

export type CaseDeferApplyRequest = CaseDeferSelectionRequest & {
  approver: string;
  deferReason?: string;
};

export type CaseDeferApplyResponse = {
  appliedCount: number;
};
