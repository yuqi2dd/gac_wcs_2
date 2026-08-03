/** 下拉选项。 */
export type OptionItem = {
  value: string;
  label: string;
};

/** 城市选项（含省份，供联动）。 */
export type CityOption = {
  stateCode: string;
  value: string;
  label: string;
};

/** 区域汇总行。 */
export type RegionRow = {
  regionCode: string;
  count: number;
  amount?: number;
};

export type RegionQueryResponse = {
  regions: RegionRow[];
  preAssignedCount: number;
};

export type AssignErrorItem = {
  errorCode: string;
  errorData: string;
};

export type PreAssignResponse = {
  errors: AssignErrorItem[];
  preAssignedCount: number;
};

/** 结果页筛选条件。 */
export type ResultQueryRequest = {
  page?: number;
  size?: number;
  regionCde?: string;
  state?: string;
  city?: string;
  lastHand?: string;
  placType?: string;
  overdueDD1?: string;
  overdueDD2?: string;
  placAmount1?: string;
  placAmount2?: string;
  fraudCode?: string;
  writeOffFlag?: string;
  vpsFlag?: string;
  absFlag?: string;
  repossStatus?: string;
  mortageFlag?: string;
  riskLevel?: string;
};

export type ResultOptionsResponse = {
  regions: OptionItem[];
  states: OptionItem[];
  cities: CityOption[];
  placTypes: OptionItem[];
  positions: OptionItem[];
};

export type ResultRow = {
  caseId: string;
  contractNo: string;
  stateName?: string;
  customerName?: string;
  taskCategoryId?: string;
  taskCategoryName?: string;
  overdueDD?: number;
  placType?: string;
  placTypeName?: string;
  placAmount?: number;
  positionId?: string;
  positionName?: string;
  absFlag?: string;
  dueDate?: string;
  hand?: string;
};

export type ResultQueryResponse = {
  list: ResultRow[];
  total: number;
  page: number;
  size: number;
};

export type UpdatePositionBatchResponse = {
  repeatedContractNos: string[];
  updatedCaseIds: string[];
};

export type UpdatePlacTypeResponse = {
  success: boolean;
  placAmount?: number;
  message?: string;
};

export type CheckAssignResponse = {
  ok: boolean;
  message: string;
};

export type AssignResultRow = {
  caseId: string;
  contractNo: string;
  stateName?: string;
  customerName?: string;
  taskCategoryName?: string;
  placTypeName?: string;
  placAmount?: number;
  positionName?: string;
  success: boolean;
};

export type AssignResponse = {
  list: AssignResultRow[];
  caseIds: string[];
};
