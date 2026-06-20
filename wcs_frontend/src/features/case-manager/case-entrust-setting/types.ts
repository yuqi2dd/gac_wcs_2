export type CaseEntrustOption = {
  value: string;
  label?: string | null;
  labelEn?: string | null;
};

export type CaseEntrustSettingInitResponse = {
  taskCategories: CaseEntrustOption[];
  regions: CaseEntrustOption[];
  isEntrustmentOptions: CaseEntrustOption[];
  restructureFlagOptions: CaseEntrustOption[];
  ptpBrokenOptions: CaseEntrustOption[];
};

export type CaseEntrustSettingQueryRequest = {
  page?: number;
  size?: number;
  taskCategoryId?: string;
  phoneNbr?: string;
  vehicleRegistrationNbr?: string;
  businessPartnerId?: string;
  bpName?: string;
  contractNo?: string;
  dueDateFrom?: string;
  dueDateTo?: string;
  paymentStatus?: string;
  etStatus?: string;
  restructureFlag?: string;
  ptpBroken?: string;
  rentalTermsMin?: string;
  rentalTermsMax?: string;
  rentalUnPaidMin?: string;
  rentalUnPaidMax?: string;
  regionCode?: string;
  od1DueDaysMin?: string;
  od1DueDaysMax?: string;
  stateNme?: string;
  isEntrustment?: string;
  mandataryUser?: string;
};

export type CaseEntrustSettingListItem = {
  taskId: string;
  taskCategoryId: string;
  taskCategoryName?: string | null;
  caseId?: string | null;
  bpName?: string | null;
  contractNo?: string | null;
  overdueDD?: string | null;
  totalODAmt?: string | null;
  stateNme?: string | null;
  cityNme?: string | null;
  cityRegion?: string | null;
  userId?: string | null;
  entrustmentUser?: string | null;
  isEntrustment?: string | null;
};

export type CaseEntrustSettingQueryResponse = {
  list: CaseEntrustSettingListItem[];
  total: number;
  page: number;
  size: number;
};

export type CaseEntrustPreloadRequest = {
  taskIds: string[];
  targetPositionId?: string;
};

export type CaseEntrustPreloadResponse = {
  taskIds: string[];
  selectedPositionId?: string | null;
  positionOptions: CaseEntrustOption[];
  userOptions: CaseEntrustOption[];
};

export type CaseEntrustSubmitRequest = {
  taskIds: string[];
  targetPositionId: string;
  targetUserIds: string[];
  days: number;
  remark?: string;
};
