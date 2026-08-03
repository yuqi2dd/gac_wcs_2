/** 外包金额类型修改 — 类型定义 */

export type OptionItem = {
  value: string;
  label: string;
};

export type AmountTypeModifyInit = {
  userId: string;
  positionId: string;
  agents: OptionItem[];
  taskCategories: OptionItem[];
  regions: OptionItem[];
  placTypes: OptionItem[];
  orderSorts: OptionItem[];
};

export type AmountTypeModifyFilters = {
  agentId?: string;
  taskCategoryId?: string;
  dueDate1?: string;
  dueDate1Op?: string;
  dueDate2?: string;
  dueDate2Op?: string;
  caseId?: string;
  vehicleRegNbr?: string;
  vehicleRegNbrOp?: string;
  businessPartnerName?: string;
  businessPartnerNameOp?: string;
  contractNo?: string;
  contractNoOp?: string;
  cityName?: string;
  cityNameOp?: string;
  stateName?: string;
  stateNameOp?: string;
  regionCode?: string;
  placType?: string;
  orderSort?: string;
};

export type AmountTypeModifyRecord = {
  taskId: string;
  caseId: string;
  regionName?: string | null;
  cityName?: string | null;
  stateName?: string | null;
  businessPartnerName?: string | null;
  contractNo?: string | null;
  overdueDays?: number | null;
  totalOverdueAmount?: string | null;
  agentName?: string | null;
  hand?: string | null;
  placDate?: string | null;
  placType?: string | null;
  placTypeLabel?: string | null;
  dueDate?: string | null;
  placAmount?: string | null;
  taskCategoryName?: string | null;
};

export type AmountTypeModifyBatchRequest = {
  caseIds?: string[];
  selectScope: 'PAGE' | 'ALL';
  placType: string;
  filters?: AmountTypeModifyFilters;
};

export type AmountTypeModifyBatchResult = {
  updatedCount: number;
};
