export type AccountEventCodeDto = {
  eventKey: string;
  mainEventType: string;
  mainEventDec?: string | null;
  subEventType: string;
  subEventDec?: string | null;
  amountCode: string;
  amountDec?: string | null;
  updateUserId?: string | null;
  updateDt?: string | null;
};

export type AccountEventCodeQueryFilters = Partial<AccountEventCodeDto>;

export type AccountEventCodeQueryResponse = {
  items: AccountEventCodeDto[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type AccountEventCodeSaveRequest = {
  eventKey: string;
  mainEventType: string;
  mainEventDec?: string | null;
  subEventType: string;
  subEventDec?: string | null;
  amountCode: string;
  amountDec?: string | null;
};

export type AccountEventCodePreUpdateResponse = {
  accountEventCode: AccountEventCodeDto;
};

