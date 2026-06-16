export type AgentRateDto = {
  agentId: string;
  agentName: string;
  rateFirst?: number;
  rateSecond?: number;
  rateThird?: number;
  rateFour?: number;
  rateFive?: number;
  rateSix?: number;
  rateSeven?: number;
  rateEight?: number;
};

export type AgentRateOption = {
  value: string;
  label: string;
};

export type AgentRateQueryResponse = {
  items: AgentRateDto[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type AgentRateViewResponse = {
  record: AgentRateDto;
};

export type AgentRatePreAddResponse = {
  agents: AgentRateOption[];
};

export type AgentRateSaveRequest = {
  agentId: string;
  rateFirst?: number;
  rateSecond?: number;
  rateThird?: number;
  rateFour?: number;
  rateFive?: number;
  rateSix?: number;
  rateSeven?: number;
  rateEight?: number;
};

export type AgentRateDeleteRequest = {
  agentId: string;
};
