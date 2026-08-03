/**
 * 外包佣金列表行。
 */
export type AgentCommissionInfoDto = {
  seq: string;
  agentId: string;
  agentName: string;
  commission?: number;
  commissionMonth?: string;
  collectionAmt?: number;
};

export type AgentCommissionInfoOption = {
  value: string;
  label: string;
};

export type AgentCommissionInfoOptionsResponse = {
  agents: AgentCommissionInfoOption[];
};

/**
 * 分页查询请求。
 */
export type AgentCommissionInfoQueryRequest = {
  page: number;
  size: number;
  /** 外包公司 ID 精确条件 */
  agentId?: string;
  /** 外包公司名称模糊条件 */
  agentName?: string;
  /** 结算月份 YYYY-MM */
  commissionMonth?: string;
};

/**
 * 分页查询响应。
 */
export type AgentCommissionInfoQueryResponse = {
  items: AgentCommissionInfoDto[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};
