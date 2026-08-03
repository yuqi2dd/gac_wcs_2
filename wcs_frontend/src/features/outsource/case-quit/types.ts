/** 外包案件手工退案前端类型定义 */

export type CaseQuitOption = {
  value: string;
  label: string;
};

/** 页面初始化：当前用户岗位与下拉选项 */
export type CaseQuitInitResponse = {
  userId: string;
  positionId: string;
  agents: CaseQuitOption[];
  taskCategories: CaseQuitOption[];
  regions: CaseQuitOption[];
};

/** 查询条件（含运算符，对齐旧 OP_/VALUE_） */
export type CaseQuitFilters = {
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
export type CaseQuitRecord = {
  taskId: string;
  caseId: string;
  regionName?: string;
  cityName?: string;
  stateName?: string;
  businessPartnerName?: string;
  contractNo?: string;
  overdueDays?: number;
  totalOdAmt?: number;
  agentName?: string;
  hand?: string;
  placDate?: string;
  dueDate?: string;
  placAmount?: number;
  taskCategoryName?: string;
};

export type SelectScope = 'PAGE' | 'ALL' | 'NONE';

export type CaseQuitQuitRequest = {
  taskIds?: string[];
  selectScope: 'PAGE' | 'ALL';
  filters: CaseQuitFilters;
};

export type CaseQuitQuitResult = {
  quitCount: number;
};
