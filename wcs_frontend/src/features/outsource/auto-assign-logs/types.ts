/** 外包自动派案记录列表行 */
export type AutoAssignLogRow = {
  id: string;
  assignDate?: string | null;
  contractNo?: string | null;
  overdueDd?: number | null;
  proposalNbr?: string | null;
  stateNme?: string | null;
  /** 外包类型码：O / A / C */
  placType?: string | null;
  placAmount?: number | string | null;
  positionId?: string | null;
  agentName?: string | null;
  hand?: string | null;
  hitLevel?: number | null;
  remark?: string | null;
  /** 是否成功码：1 成功 / 0 失败 */
  isSuccess?: string | null;
  failReason?: string | null;
  dueDate?: string | null;
  assignPerson?: string | null;
};

/** 查询过滤条件，对齐旧 JSP 三个条件 */
export type AutoAssignLogFilters = {
  assignDateStart?: string;
  assignDateEnd?: string;
  isSuccess?: string;
  positionId?: string;
};

/** 页面默认派案日期区间 */
export type AutoAssignLogDefaults = {
  assignDateStart: string;
  assignDateEnd: string;
};
