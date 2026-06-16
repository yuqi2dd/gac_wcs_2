export type LogonHisRecord = {
  logonEntityId: number;
  userId?: string | null;
  clientIp?: string | null;
  loginTime?: string | null;
  logoutTime?: string | null;
  logoutType?: string | null;
  loginResult?: string | null;
};

export type LogonHisFilters = {
  userId?: string;
  clientIp?: string;
  loginTimeStart?: string;
  loginTimeEnd?: string;
};
