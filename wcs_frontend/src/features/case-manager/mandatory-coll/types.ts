import type { PageInfo, SearchPayload } from '@/shared/http';

export type MandatoryCollStageOption = {
  value: string;
  label: string;
};

export type MandatoryCollCreateFilters = {
  contractNo?: string;
  contractNoOperator?: string;
  proposalNo?: string;
  proposalNoOperator?: string;
  customerName?: string;
  customerNameOperator?: string;
  phoneNo?: string;
  phoneNoOperator?: string;
  idType?: string;
  idNumber?: string;
  idNumberOperator?: string;
  plateNumber?: string;
  plateNumberOperator?: string;
  cityCode?: string;
  requestStatusCode?: string;
  requestStatusOperator?: string;
  orderByField?: string;
  orderSort?: string;
};

export type MandatoryCollCreateRow = {
  contractId?: string | null;
  contractNo?: string | null;
  businessPartnerName?: string | null;
  requestStatusDesc?: string | null;
  financialProductName?: string | null;
  viewTaskId?: string | null;
  viewTaskCategoryId?: string | null;
  viewType?: string | null;
  viewable: boolean;
};

export type MandatoryCollManageFilters = {
  contractNo?: string;
  stageTag?: string;
  isOut?: string;
  inCase?: string;
};

export type MandatoryCollManageRow = {
  contractId?: string | null;
  contractNo?: string | null;
  businessPartnerName?: string | null;
  requestStatusDesc?: string | null;
  financialProductName?: string | null;
  stageTag?: string | null;
  outTag?: string | null;
  inCase?: string | null;
  inTime?: string | null;
  updateTime?: string | null;
  updateUser?: string | null;
  viewTaskId?: string | null;
  viewTaskCategoryId?: string | null;
  viewType?: string | null;
  viewable: boolean;
};

export type MandatoryCollHistoryRow = {
  contractNo?: string | null;
  operationType?: string | null;
  operationTypeLabel?: string | null;
  tagCode?: string | null;
  tagLabel?: string | null;
  operator?: string | null;
  operateTime?: string | null;
};

export type MandatoryCollBatchActionResult = {
  successCount: number;
  skippedCount: number;
  skippedContractNos?: string[] | null;
};

export type MandatoryCollCreateQueryPayload = SearchPayload<MandatoryCollCreateFilters>;
export type MandatoryCollManageQueryPayload = SearchPayload<MandatoryCollManageFilters>;
export type MandatoryCollCreatePage = PageInfo<MandatoryCollCreateRow>;
export type MandatoryCollManagePage = PageInfo<MandatoryCollManageRow>;
