export type AgentOutsourceCaseOption = {
  value: string;
  label?: string | null;
  labelEn?: string | null;
  assignMethod?: string | null;
};

export type AgentOutsourceCaseInitResponse = {
  agentList: AgentOutsourceCaseOption[];
  taskCategoryOptions: AgentOutsourceCaseOption[];
  iscsuser: boolean;
  selectedTaskCategoryId?: string | null;
  assignMethod?: string | null;
};

export type AgentOutsourceCaseQueryRequest = {
  page?: number;
  size?: number;
  taskCategoryId?: string;
  bpName?: string;
  contractNo?: string;
  createTime?: string;
  province?: string;
  city?: string;
  actionCode?: string;
  overdueDD1?: string;
  overdueDD2?: string;
  outstandingAmt1?: string;
  outstandingAmt2?: string;
  writeoffStatus?: string;
  repossStatus?: string;
  agentId?: string;
  absFlag?: string;
  firstOrderField?: string;
  firstSort?: string;
  secondOrderField?: string;
  secondSort?: string;
};

export type AgentOutsourceCaseListItem = {
  taskId: string;
  taskCategoryId: string;
  caseId: string;
  bpName?: string | null;
  occupation?: string | null;
  totalOdDays?: string | null;
  totalOdAmt?: string | null;
  product?: string | null;
  carStyle?: string | null;
  contractNo?: string | null;
  provinceName?: string | null;
  cityName?: string | null;
  lastActionName?: string | null;
  agentName?: string | null;
  lastActionTime?: string | null;
  loanAmount?: string | null;
  unpaidPrincipal?: string | null;
  downpaymentPct?: string | null;
  createTime?: string | null;
  ptpFlag?: string | null;
  writeoffStatus?: string | null;
  repossStatus?: string | null;
  absFlag?: string | null;
  contractId?: string | null;
};

export type AgentOutsourceCaseQueryResponse = {
  list: AgentOutsourceCaseListItem[];
  total: number;
  page: number;
  size: number;
  selectedTaskCategoryId?: string | null;
  assignMethod?: string | null;
};
