/**
 * 催收员坐席映射前端类型定义。
 */

export type UserAgentDto = {
  seq: number;
  userId: string;
  agentId: string;
  phoneNum: string;
  modifyUser?: string | null;
  modifyDatetime?: string | null;
};

export type UserAgentOption = {
  value: string;
  labelCn?: string;
  labelEn?: string;
  labelI18N?: string;
};

export type UserAgentQueryFilters = {
  userId?: string;
  agentId?: string;
  phoneNum?: string;
};

export type UserAgentQueryResponse = {
  items: UserAgentDto[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type UserAgentSaveRequest = {
  seq?: number;
  userId: string;
  agentId: string;
  phoneNum: string;
};

export type UserAgentPreAddResponse = {
  users: UserAgentOption[];
};

export type UserAgentPreUpdateResponse = {
  userAgent: UserAgentDto;
};
