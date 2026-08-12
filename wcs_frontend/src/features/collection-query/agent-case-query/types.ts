export type AgentCaseQueryOperator = '=' | 'like' | 'in' | '<=' | '>=';

export type AgentCaseQueryRequest = {
  page?: number;
  size?: number;
  orderBy?: string;
  orderSort?: 'asc' | 'desc';
  phoneNbr?: string;
  phoneNbrOperator?: AgentCaseQueryOperator;
  customerPhoneNbr?: string;
  customerPhoneNbrOperator?: AgentCaseQueryOperator;
  vehicleRegNbr?: string;
  vehicleRegNbrOperator?: AgentCaseQueryOperator;
  businessPartnerName?: string;
  businessPartnerNameOperator?: AgentCaseQueryOperator;
  contractNo?: string;
  contractNoOperator?: AgentCaseQueryOperator;
  agentName?: string;
  agentNameOperator?: AgentCaseQueryOperator;
  dueDate?: string;
  dueDateOperator?: AgentCaseQueryOperator;
  categoryName?: string;
  categoryNameOperator?: AgentCaseQueryOperator;
  requestStatusCde?: string;
  etStatus?: string;
  balloonRestructureStatus?: string;
  ptpResult?: string;
  rentalTerms?: string;
  rentalTermsOperator?: AgentCaseQueryOperator;
  unPaidRentals?: string;
  unPaidRentalsOperator?: AgentCaseQueryOperator;
  regionCde?: string;
  paymentDD?: string;
  paymentDDOperator?: AgentCaseQueryOperator;
  overdueDD?: string;
  overdueDDOperator?: AgentCaseQueryOperator;
  overdueDD1?: string;
  overdueDD1Operator?: AgentCaseQueryOperator;
  stateNme?: string;
  stateNmeOperator?: AgentCaseQueryOperator;
  totalPaidAmt?: string;
  totalPaidAmtOperator?: AgentCaseQueryOperator;
  buildingNme?: string;
  buildingNmeOperator?: AgentCaseQueryOperator;
  addressDetail?: string;
  addressDetailOperator?: AgentCaseQueryOperator;
};

export type AgentCaseQueryRow = {
  taskId?: string | null;
  caseId: string;
  contractId?: string | null;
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
  litigaFlag?: string | null;
  writeOffFlag?: string | null;
  strawbuyerName?: string | null;
  taskCategoryNameCn?: string | null;
  riskLevel?: string | null;
  fraudCode?: string | null;
};

export type AgentCaseQueryResponse = {
  list: AgentCaseQueryRow[];
  total: number;
  page: number;
  size: number;
};

export type AgentCaseQueryOption = {
  value: string;
  label: string;
};

export type AgentCaseQueryOptionsResponse = {
  options: Record<string, AgentCaseQueryOption[]>;
};
