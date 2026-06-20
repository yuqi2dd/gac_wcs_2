export type CmsHistorySection<T> = {
  visible: boolean;
  missingDependency?: string | null;
  rows: T[];
};

export type CollectionFollowInfoRow = {
  executionDate?: string | null;
  collectionResult?: string | null;
  commitDate?: string | null;
  reviewDate?: string | null;
  handler?: string | null;
  commitAmount?: string | null;
  fieldVisitStatus?: string | null;
  fieldVisitDate?: string | null;
  specialCaseFlag?: string | null;
  strawBuyerFlag?: string | null;
  strawBuyerName?: string | null;
  strawBuyerIdNumber?: string | null;
  collectionComment?: string | null;
  specialMemo?: string | null;
};

export type TransDetailInfoRow = {
  creditAmount?: string | null;
  rentalId?: string | null;
  executionDate?: string | null;
  transactionDescription?: string | null;
};

export type RepossInfoRow = {
  assetId?: string | null;
  repossessionPartnerId?: string | null;
  repossessionDate?: string | null;
  repossessionPlace?: string | null;
  estimateValueAmount?: string | null;
  estimateRefundAmount?: string | null;
  storageFeeAmount?: string | null;
};

export type RepossAgentInfoRow = {
  customerName?: string | null;
  customerRole?: string | null;
  assignDate?: string | null;
  agentFee?: string | null;
};

export type FieldHisInfoRow = {
  customerName?: string | null;
  customerRole?: string | null;
  appointmentDate?: string | null;
  priority?: string | null;
  memo?: string | null;
};

export type LitHearHistoryRow = {
  litigationId?: string | null;
  hearingDate?: string | null;
  nextHearingDate?: string | null;
  hearingDescription?: string | null;
};

export type LitHearDetailHistoryRow = {
  litigationId?: string | null;
  bpCourtId?: string | null;
  caseNumber?: string | null;
  caseFileDate?: string | null;
  petitionAmount?: string | null;
  caseStatus?: string | null;
  claimSentDate?: string | null;
};

export type AgentReceivableRow = {
  outsourcingDate?: string | null;
  contractNumber?: string | null;
  customerName?: string | null;
  outsourcingType?: string | null;
  outsourcingAmount?: string | null;
  ocaName?: string | null;
  occupation?: string | null;
  overdueDays?: string | null;
  whichHand?: string | null;
  vehicleIdentificationNumber?: string | null;
  carColorOrContractNumber?: string | null;
  terDate?: string | null;
  isSend?: string | null;
  sevenDayReportDate?: string | null;
  sevenDayReportComment?: string | null;
  thirtyDayReportDate?: string | null;
  thirtyDayReportComment?: string | null;
  fourtyfiveDayReportDate?: string | null;
  fourtyfiveDayReportComment?: string | null;
  fourtyfiveDayAfterComment?: string | null;
  dueDate?: string | null;
  amountCollected?: string | null;
  paymentCollectedDate?: string | null;
  howTimeCollectMoney?: string | null;
  commissionRate?: string | null;
  commissionPaid?: string | null;
  finalOutcome?: string | null;
  followStatus?: string | null;
  followName?: string | null;
};

export type AgentRespossRow = {
  outsourcingDate?: string | null;
  contractNumber?: string | null;
  customerName?: string | null;
  outsourcingType?: string | null;
  outsourcingAmount?: string | null;
  ocaName?: string | null;
  occupation?: string | null;
  overdueDays?: string | null;
  whichHand?: string | null;
  vehicleIdentificationNumber?: string | null;
  carColorOrContractNumber?: string | null;
  terDate?: string | null;
  repossessionDate?: string | null;
  sevenDayReportDate?: string | null;
  sevenDayReportComment?: string | null;
  thirtyDayReportDate?: string | null;
  thirtyDayReportComment?: string | null;
  fourtyfiveDayReportDate?: string | null;
  fourtyfiveDayReportComment?: string | null;
  fourtyfiveDayAfterComment?: string | null;
  amountCollected?: string | null;
  paymentCollectedDate?: string | null;
  howTimeCollectMoney?: string | null;
  commissionRate?: string | null;
  commissionPaid?: string | null;
  followStatus?: string | null;
  followName?: string | null;
  payDate?: string | null;
  repossessionTime?: string | null;
  storageAddress?: string | null;
  handOverContact?: string | null;
  contactName?: string | null;
  keyValue?: string | null;
  remark?: string | null;
};

export type DisposalVehicleTypeRow = {
  orderSeq?: string | null;
  customerName?: string | null;
  contractId?: string | null;
  vehicleNo?: string | null;
  carType?: string | null;
  assetRegistDate?: string | null;
  repossessedDate?: string | null;
  currentStatus?: string | null;
  executeInfo?: string | null;
  salesProgress?: string | null;
  expectedCompleted?: string | null;
  followInfo?: string | null;
};

export type DisposalVehicleDetailRow = {
  orderSeq?: string | null;
  customerName?: string | null;
  contractId?: string | null;
  vehicleNo?: string | null;
  carType?: string | null;
  assetRegistDate?: string | null;
  repossessedDate?: string | null;
  carPrice?: string | null;
  amountFinanced?: string | null;
  returnClientDate?: string | null;
  estimatePrice?: string | null;
  thirdpartyEstimatedPrice?: string | null;
  estimatingProblem?: string | null;
  quotation1?: string | null;
  quotation2?: string | null;
  quotation3?: string | null;
  receivedAmount?: string | null;
  etDate?: string | null;
  principalAmount?: string | null;
  principalOutstanding?: string | null;
  overdueRentals?: string | null;
  interestReceivables?: string | null;
  etPct?: string | null;
  outstandingOverdueInterest?: string | null;
  totalAmount?: string | null;
  sundryCharges?: string | null;
  storageAddress?: string | null;
  repossessionAgency?: string | null;
  handoverPerson?: string | null;
  keyKeeper?: string | null;
  overdueReason?: string | null;
  nextStep?: string | null;
  status?: string | null;
  notes?: string | null;
  remark?: string | null;
};

export type LitHisRecordDetailRow = {
  orderSeq?: string | null;
  outsourcingDate?: string | null;
  contractId?: string | null;
  applicationNo?: string | null;
  customerName?: string | null;
  courtInstitution?: string | null;
  outsourcingFirms?: string | null;
  firmsFollowStatus?: string | null;
  caseStatus?: string | null;
  terDate?: string | null;
  arbitrationTime?: string | null;
  registrationDate?: string | null;
  oneCaseNo?: string | null;
  firstTimeLitfeesTime?: string | null;
  preLitfeesAmount?: string | null;
  payCourtCostsTime?: string | null;
  payCourtCosts?: string | null;
  arbitrationMediationDate?: string | null;
  applicationDate?: string | null;
  executeCaseNo?: string | null;
  executeCourt?: string | null;
  remark?: string | null;
};

export type CmsMemoRow = {
  memoContent?: string | null;
  insertedBy?: string | null;
  executionDate?: string | null;
};

export type CmsHistoryTabDto = {
  caseId: string;
  contractId?: string | null;
  contractNo?: string | null;
  collectionFollowInfo: CmsHistorySection<CollectionFollowInfoRow>;
  transDetailInfo: CmsHistorySection<TransDetailInfoRow>;
  repossInfo: CmsHistorySection<RepossInfoRow>;
  repossAgentInfo: CmsHistorySection<RepossAgentInfoRow>;
  fieldHisInfo: CmsHistorySection<FieldHisInfoRow>;
  litHearHistory: CmsHistorySection<LitHearHistoryRow>;
  litHearDetailHistory: CmsHistorySection<LitHearDetailHistoryRow>;
  agentReceivable: CmsHistorySection<AgentReceivableRow>;
  agentResposs: CmsHistorySection<AgentRespossRow>;
  disposalVehicleType: CmsHistorySection<DisposalVehicleTypeRow>;
  disposalVehicleDetail: CmsHistorySection<DisposalVehicleDetailRow>;
  litHisRecordDetail: CmsHistorySection<LitHisRecordDetailRow>;
  cmsMemoHistory: CmsHistorySection<CmsMemoRow>;
};
