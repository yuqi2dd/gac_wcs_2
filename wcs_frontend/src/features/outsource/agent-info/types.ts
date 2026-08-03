/** 外包公司信息管理前端类型定义。 */

export type OptionItem = {
  value: string;
  label: string;
};

/** 列表/详情记录。 */
export type AgentInfoDto = {
  agentId: string;
  agentName?: string | null;
  shortName?: string | null;
  isKey?: string | null;
  agentType?: string | null;
  positionId?: string | null;
  positionName?: string | null;
  partnerShip?: string | null;
  partnerStartDate?: string | null;
  partnerEndDate?: string | null;
  area?: string | null;
  state?: string | null;
  city?: string | null;
  phone?: string | null;
  contactPerson?: string | null;
  director?: string | null;
  directorPhone?: string | null;
  currentPartner?: string | null;
  advantageRegional?: string | null;
  skilled?: string | null;
  isIntroducer?: string | null;
  evaluate?: string | null;
  remark?: string | null;
};

/** 查询筛选与排序。 */
export type AgentInfoQueryRequest = {
  page?: number;
  size?: number;
  agentId?: string;
  agentName?: string;
  partnerEndDateFrom?: string;
  partnerEndDateTo?: string;
  agentType?: string;
  partnerShip?: string;
  isKey?: string;
  orderField?: string;
  orderSort?: string;
};

export type AgentInfoQueryResponse = {
  list: AgentInfoDto[];
  total: number;
  page: number;
  size: number;
};

export type AgentInfoOptionsResponse = {
  agents: OptionItem[];
  agentTypes: OptionItem[];
  partnerShips: OptionItem[];
  yesOrNo: OptionItem[];
  positions: OptionItem[];
  record?: AgentInfoDto | null;
};

export type PositionCheckResponse = {
  available: boolean;
  agentName?: string | null;
};

/** 新增/编辑提交体。 */
export type AgentInfoSaveRequest = {
  agentId?: string;
  agentName: string;
  shortName: string;
  isKey: string;
  agentType: string;
  positionId: string;
  partnerShip: string;
  partnerStartDate: string;
  partnerEndDate: string;
  area?: string;
  state?: string;
  city: string;
  phone?: string;
  contactPerson?: string;
  director?: string;
  directorPhone?: string;
  currentPartner?: string;
  advantageRegional?: string;
  skilled?: string;
  isIntroducer?: string;
  evaluate?: string;
  remark?: string;
};
