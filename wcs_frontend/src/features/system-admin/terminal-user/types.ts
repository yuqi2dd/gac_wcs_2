export type TerminalUserRecord = {
  id: string;
  userId: string;
  terminalId: string;
  positionId: string;
  isValid?: string | null;
  isMonitor?: string | null;
  isLeader?: string | null;
  createUser?: string | null;
  createDatetime?: string | null;
  updateUser?: string | null;
  updateDatetime?: string | null;
};

export type TerminalUserFilters = Partial<
  Pick<TerminalUserRecord, 'userId' | 'terminalId' | 'positionId' | 'isValid'>
>;

export type TerminalUserOption = {
  value: string;
  labelKey: string;
};

export type TerminalUserQueryResponse = {
  items: TerminalUserRecord[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type TerminalUserPreAddResponse = {
  validOptions: TerminalUserOption[];
  monitorOptions: TerminalUserOption[];
  leaderOptions: TerminalUserOption[];
};

export type TerminalUserDetail = TerminalUserRecord;

export type TerminalUserCreatePayload = {
  userId: string;
  terminalId: string;
  positionId: string;
  isValid: string;
  isMonitor: string;
  isLeader: string;
};

export type TerminalUserUpdatePayload = TerminalUserCreatePayload & {
  id: string;
};

export type TerminalUserDeletePayload = {
  id: string;
};

export type TerminalUserCheckAddResponse = {
  ajaxString: string;
};
