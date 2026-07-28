export type CollectionTaskCategory = {
  taskCategoryId: string;
  taskCategoryNameCn?: string | null;
  taskCategoryNameEn?: string | null;
  taskCount: number;
  newTaskCount: number;
  handledCount: number;
  type: string;
};

export type CollectionTaskQueryRequest = {
  page?: number;
  size?: number;
  taskCategoryId?: string;
  type?: string;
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
  scoreCard1?: string;
  scoreCard2?: string;
  m2RiskLevel?: string;
  writeoffStatus?: string;
  repossStatus?: string;
  agentId?: string;
  jlFlag?: string;
  absFlag?: string;
  lawstep?: string;
  firstOrderField?: string;
  firstSort?: string;
  secondOrderField?: string;
  secondSort?: string;
};

export type CollectionTaskListItem = {
  taskId: string;
  taskCategoryId: string;
  caseId: string;
  contractNo?: string | null;
  contractId?: string | null;
  bpName?: string | null;
  provinceName?: string | null;
  cityName?: string | null;
  regionName?: string | null;
  dealerName?: string | null;
  occupation?: string | null;
  product?: string | null;
  carStyle?: string | null;
  appointTime?: string | null;
  createTime?: string | null;
  lastActionName?: string | null;
  lastActionTime?: string | null;
  riskLevel?: string | null;
  scoreCard?: string | null;
  m2RiskLevel?: string | null;
  m2ScoreCard?: string | null;
  totalOdDays?: string | null;
  totalOdAmt?: string | null;
  writeOffFlagRaw?: string | null;
  loanAmount?: string | null;
  unpaidPrincipal?: string | null;
  ptpFlag?: string | null;
  writeoffStatus?: string | null;
  repossStatus?: string | null;
  jlFlag?: string | null;
  absFlag?: string | null;
  lawstep?: string | null;
  outsourceFlag?: string | null;
  repairStatus?: string | null;
  parallelFlag?: string | null;
  userId?: string | null;
  rowColor?: string | null;
  assignType?: string | null;
};

export type CollectionTaskOperation = {
  operateCode: string;
  operateName?: string | null;
  operateNameEn?: string | null;
  buttonOrder?: number | null;
};

export type CollectionTaskTabPage = {
  tabPageCode: string;
  tabPageName?: string | null;
  tabPageNameEn?: string | null;
  tabPageScript?: string | null;
  tabPageUrl?: string | null;
  pageOrder?: number | null;
};

export type CollectionTaskNavigationContext = {
  taskCategoryId?: string | null;
  type?: string | null;
  currentTaskId?: string | null;
};

export type CollectionTaskDetailDto = {
  taskId: string;
  taskCategoryId: string;
  taskCategoryName?: string | null;
  caseTypeId?: string | null;
  caseId?: string | null;
  contractNo?: string | null;
  contractId?: string | null;
  bpName?: string | null;
  positionId?: string | null;
  positionName?: string | null;
  userId?: string | null;
  userName?: string | null;
  provinceName?: string | null;
  cityName?: string | null;
  regionName?: string | null;
  dealerName?: string | null;
  occupation?: string | null;
  product?: string | null;
  carStyle?: string | null;
  appointTime?: string | null;
  createTime?: string | null;
  lastActionName?: string | null;
  lastActionTime?: string | null;
  riskLevel?: string | null;
  scoreCard?: string | null;
  m2RiskLevel?: string | null;
  m2ScoreCard?: string | null;
  totalOdDays?: string | null;
  totalOdAmt?: string | null;
  loanAmount?: string | null;
  unpaidPrincipal?: string | null;
  ptpFlag?: string | null;
  writeoffStatus?: string | null;
  repossStatus?: string | null;
  jlFlag?: string | null;
  absFlag?: string | null;
  lawstep?: string | null;
  repairStatus?: string | null;
  parallelFlag?: string | null;
  canTransfer: boolean;
  canCloseManual: boolean;
  canCloseClosing: boolean;
  operations: CollectionTaskOperation[];
  tabPages: CollectionTaskTabPage[];
  navigationContext: CollectionTaskNavigationContext;
};

export type CollectionTaskQueryResponse = {
  categories: CollectionTaskCategory[];
  selectedTaskCategoryId?: string | null;
  selectedType?: string | null;
  list: CollectionTaskListItem[];
  total: number;
  page: number;
  size: number;
  /** 当前岗位是否为外包/诉讼/收车等专员，控制「导入车辆信息」显隐 */
  csUser?: boolean;
};

/** 车辆信息 Excel 导入结果 */
export type CarInfoImportResult = {
  success: boolean;
  messages: string[];
};

export type CollectionTaskNextTaskResponse = {
  /** 无下一条时为 null */
  taskId?: string | null;
  taskCategoryId?: string | null;
  type?: string | null;
};

export type CollectionTaskTransferOption = {
  value: string;
  label?: string | null;
  labelEn?: string | null;
};

export type CollectionTaskTransferOptionsResponse = {
  taskId: string;
  currentTaskCategoryId?: string | null;
  selectedTaskCategoryId?: string | null;
  selectedPositionId?: string | null;
  taskCategories: CollectionTaskTransferOption[];
  positions: CollectionTaskTransferOption[];
  users: CollectionTaskTransferOption[];
};

export type CollectionTaskTransferRequest = {
  taskId: string;
  targetTaskCategoryId: string;
  targetPositionId: string;
  targetUserId?: string;
};

export type CollectionTaskBatchDesensitizationResponse = {
  successCount: number;
  failCount: number;
  failMessages?: string[] | null;
};

/** 催收行动下拉选项 */
export type CollectionActionOption = {
  value: string;
  label?: string | null;
  ptpFlag?: string | null;
  appointDay?: number | null;
};

/** 催收行动表单初始化选项 */
export type CollectionActionOptionsResponse = {
  collectionCodes: CollectionActionOption[];
  linkMan: CollectionActionOption[];
  linkMethod: CollectionActionOption[];
  businessDateTime?: string | null;
};

/** 保存催收行动请求 */
export type CollectionActionRequest = {
  collectionCodeId: string;
  ptpFlag?: string;
  ptpAmount?: string;
  ptpDate?: string;
  linkMan?: string;
  linkMethod?: string;
  notifyDate?: string;
  memo?: string;
  getNext?: boolean;
};

/** 保存催收行动结果 */
export type CollectionActionResponse = {
  collectionId: string;
  closeReview: boolean;
};
