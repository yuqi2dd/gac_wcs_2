/** 佣金计算基数列表/详情行 */
export type CommissionRateDto = {
  id: string;
  agentId: string;
  agentName: string;
  placType: string;
  placTypeLabel: string;
  overdueMin?: number;
  overdueMax?: number;
  repossMin?: number;
  repossMax?: number;
  commissionRate?: number;
};

/** 下拉选项 */
export type CommissionRateOption = {
  value: string;
  label: string;
};

/** 分页查询结果 */
export type CommissionRateQueryResponse = {
  items: CommissionRateDto[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type CommissionRateViewResponse = {
  record: CommissionRateDto;
};

export type CommissionRatePreAddResponse = {
  agents: CommissionRateOption[];
  placTypes: CommissionRateOption[];
};

/** 新增/更新请求 */
export type CommissionRateSaveRequest = {
  id?: string;
  agentId: string;
  placType: string;
  overdueMin: number;
  overdueMax: number;
  repossMin: number;
  repossMax: number;
  commissionRate: number;
};

export type CommissionRateDeleteRequest = {
  id: string;
};

/** Excel 导入结果 */
export type CommissionRateImportResult = {
  success: boolean;
  messages: string[];
};
