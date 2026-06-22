export type InfoRepairLoanInfo = {
  businessPartnerName?: string | null;
  contractNo?: string | null;
  nidNbr?: string | null;
  proposalNbr?: string | null;
  cityName?: string | null;
};

export type InfoRepairVehicleInfo = {
  vehicleRegNbr?: string | null;
  carColour?: string | null;
  vinNbr?: string | null;
  engineNbr?: string | null;
  assetModelDsc?: string | null;
};

export type InfoRepairPhoneRow = {
  id: string;
  role?: string | null;
  businessName?: string | null;
  phoneType?: string | null;
  phoneNbr?: string | null;
  source?: string | null;
  isValid?: string | null;
  remark?: string | null;
  updateUser?: string | null;
  updateTime?: string | null;
};

export type InfoRepairAddressRow = {
  id: string;
  role?: string | null;
  businessName?: string | null;
  addressType?: string | null;
  addressDetail?: string | null;
  source?: string | null;
  isValid?: string | null;
  remark?: string | null;
  updateUser?: string | null;
  updateTime?: string | null;
};

export type InfoRepairOutsocRow = {
  id: string;
  outsocName?: string | null;
  isValid?: string | null;
  remark?: string | null;
  updateUser?: string | null;
  updateTime?: string | null;
};

export type InfoRepairAdminAreaRow = {
  stateName?: string | null;
  cityName?: string | null;
  townArea?: string | null;
  villageStreet?: string | null;
  data?: string | null;
};

export type InfoRepairSecurityRow = {
  dataType?: string | null;
  stateName?: string | null;
  cityName?: string | null;
  data?: string | null;
};

export type InfoRepairRegionOption = {
  code: string;
  name?: string | null;
};

export type InfoRepairTabDto = {
  smeMode: boolean;
  loanInfo: InfoRepairLoanInfo;
  vehicleInfo?: InfoRepairVehicleInfo | null;
  carRemark?: string | null;
  phones: InfoRepairPhoneRow[];
  addresses: InfoRepairAddressRow[];
  outsocs: InfoRepairOutsocRow[];
  adminAreas: InfoRepairAdminAreaRow[];
  securityList: InfoRepairSecurityRow[];
  repairStatus?: string | null;
};

export type InfoRepairFeedbackDetail = {
  feedbackId: string;
  feedbackType: string;
  caseId?: string | null;
  isValid?: string | null;
  remark?: string | null;
  history: InfoRepairFeedbackHistoryRow[];
};

export type InfoRepairFeedbackHistoryRow = {
  isValid?: string | null;
  remark?: string | null;
  updateUser?: string | null;
  updateTime?: string | null;
};

export type PhoneSavePayload = {
  caseId: string;
  contractNo?: string;
  role: string;
  businessName: string;
  phoneType: string;
  phoneNbr: string;
  source: string;
  isValid: string;
  remark?: string;
};

export type AddressSavePayload = {
  caseId: string;
  contractNo?: string;
  role: string;
  businessName: string;
  addressType: string;
  addressDetail: string;
  source: string;
  isValid: string;
  remark?: string;
};

export type OutsocSavePayload = {
  caseId: string;
  contractNo?: string;
  outsocName: string;
  isValid: string;
  remark?: string;
};

export type FeedbackSavePayload = {
  caseId: string;
  feedbackId: string;
  feedbackType: string;
  isValid: string;
  remark?: string;
};

export type CarRemarkPayload = {
  caseId: string;
  contractNo?: string;
  carRemark?: string;
};

export type StatusSavePayload = {
  caseId: string;
  contractNo?: string;
  status: string;
};

export type RecordKind = 'phone' | 'address' | 'outsoc';

export type FeedbackTarget = {
  feedbackId: string;
  feedbackType: 'P' | 'A' | 'O';
};
