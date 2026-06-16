export type OutboundPhoneOption = {
  value: string;
  labelCn?: string | null;
  labelEn?: string | null;
};

export type OutboundPhoneRecord = {
  sapId: string;
  phoneNo: string;
  isValid: string;
  updateUserId?: string | null;
  updateDt?: string | null;
};

export type OutboundPhoneQueryFilters = Partial<
  Pick<OutboundPhoneRecord, 'phoneNo' | 'isValid' | 'updateUserId' | 'updateDt'>
>;

export type OutboundPhoneQueryResponse = {
  items: OutboundPhoneRecord[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
};

export type OutboundPhoneSaveRequest = {
  sapId?: string | null;
  phoneNo: string;
  isValid: string;
};

export type OutboundPhonePreAddResponse = {
  validOptions: OutboundPhoneOption[];
};

export type OutboundPhonePreUpdateResponse = {
  validOptions: OutboundPhoneOption[];
  outboundPhone: OutboundPhoneRecord;
};

export type OutboundPhoneCheckResponse = {
  exists: boolean;
};

export type OutboundPhoneCategoryOption = {
  taskCategoryId: string;
  taskCategoryNameCn?: string | null;
  taskCategoryNameEn?: string | null;
};

export type OutboundPhoneCategoryMappingRow = {
  id: string;
  taskCategoryId: string;
  taskCategoryNameCn?: string | null;
  taskCategoryNameEn?: string | null;
  phoneNo: string;
};

export type OutboundPhoneCategoryMappingPreAddResponse = {
  phoneOptions: OutboundPhoneOption[];
  taskCategoryOptions: OutboundPhoneCategoryOption[];
};

export type OutboundPhoneCategoryMappingAddRequest = {
  phoneNo: string;
  taskCategoryId: string;
};

