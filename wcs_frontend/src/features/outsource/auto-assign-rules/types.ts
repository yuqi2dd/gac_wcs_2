/** 外包自动派案规则前端类型定义。 */

/** 下拉选项。 */
export type OptionItem = {
  value: string;
  label: string;
};

/** 规则列表/详情行。 */
export type AutoAssignRuleDto = {
  id: string;
  overdueDdStart: number;
  overdueDdEnd: number;
  placType: string;
  placTypeLabel?: string;
  weightCondition: string;
  weightConditionLabel?: string;
  weightScope: string;
  weightScopeLabel?: string;
  returnDate?: string | null;
  assignFrequency?: number | null;
  status?: string | null;
};

/** 规则新增/编辑请求。 */
export type AutoAssignRuleSaveRequest = {
  overdueDdStart: number;
  overdueDdEnd: number;
  placType: string;
  weightCondition: string;
  weightScope: string;
  returnDate?: string | null;
  assignFrequency: number;
};

/** 表单下拉选项响应。 */
export type AutoAssignRuleOptionsResponse = {
  placTypes: OptionItem[];
  weightConditions: OptionItem[];
  weightScopes: OptionItem[];
};

/** 逾期区间重叠检查结果。 */
export type OverlapCheckResponse = {
  passed: boolean;
  message: string;
};

/** OCA 明细行。 */
export type AutoAssignOcaDto = {
  ruleId: string;
  agentId: string;
  agentName?: string | null;
  positionId: string;
  weight: number;
};

/** OCA 新增预处理响应。 */
export type AutoAssignOcaPreAddResponse = {
  ruleId: string;
  agents: OptionItem[];
};

/** OCA 新增请求。 */
export type AutoAssignOcaCreateRequest = {
  agentId: string;
  positionId: string;
  weight: number;
};

/** OCA 编辑请求。 */
export type AutoAssignOcaUpdateRequest = {
  agentId: string;
  positionId: string;
  weight: number;
};
