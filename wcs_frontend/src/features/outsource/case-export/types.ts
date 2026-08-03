/**
 * 外包案件导出前端类型定义。
 */

export type CaseExportOperator = '=' | 'like' | 'in' | '<=' | '>=';

export type CaseExportOption = {
  value: string;
  label: string;
};

export type CaseExportInitResponse = {
  agents: CaseExportOption[];
  taskCategories: CaseExportOption[];
  regions: CaseExportOption[];
  userId: string;
  positionId: string;
};

export type CaseExportQueryRequest = {
  page?: number;
  size?: number;
  orderBy?: string;
  orderSort?: 'asc' | 'desc';
  agentId?: string;
  taskCategoryId?: string;
  dueDate1?: string;
  dueDate1Operator?: CaseExportOperator;
  dueDate2?: string;
  dueDate2Operator?: CaseExportOperator;
  caseId?: string;
  vehicleRegNbr?: string;
  vehicleRegNbrOperator?: CaseExportOperator;
  businessPartnerName?: string;
  businessPartnerNameOperator?: CaseExportOperator;
  contractNo?: string;
  contractNoOperator?: CaseExportOperator;
  cityNme?: string;
  cityNmeOperator?: CaseExportOperator;
  stateNme?: string;
  stateNmeOperator?: CaseExportOperator;
  regionCde?: string;
};

export type CaseExportRow = {
  taskId: string;
  caseId: string;
  regionName?: string | null;
  cityNme?: string | null;
  stateNme?: string | null;
  businessPartnerName?: string | null;
  contractNo?: string | null;
  overdueDD?: string | null;
  totalOdAmt?: string | null;
  agentName?: string | null;
  hand?: string | null;
  placDate?: string | null;
  dueDate?: string | null;
  placAmount?: string | null;
  taskCategoryNameCn?: string | null;
};

export type CaseExportQueryResponse = {
  list: CaseExportRow[];
  total: number;
  page: number;
  size: number;
};

export type CaseExportSelectMode = 'selected' | 'page' | 'all';

export type CaseExportExportRequest = {
  selectMode: CaseExportSelectMode;
  caseIds?: string[];
  query?: CaseExportQueryRequest;
};
