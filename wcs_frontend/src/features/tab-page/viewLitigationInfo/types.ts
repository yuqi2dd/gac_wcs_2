export type ViewLitigationInfoBasicInfo = {
  customerName?: string | null;
  contractNo?: string | null;
  lawsuitSn?: string | null;
  customerIdNo?: string | null;
  coborrowerName?: string | null;
  lawStep?: string | null;
  internalContractNbr?: string | null;
  coborrowerIdNo?: string | null;
  guaranteeName?: string | null;
  guaranteeIdNo?: string | null;
  provinceName?: string | null;
  regionName?: string | null;
  vehicleRegNbr?: string | null;
  agentStartDate?: string | null;
  outsourcingEvent?: string | null;
  propertyTypeDescription?: string | null;
  hasContractOrig?: string | null;
  hasContractCopy?: string | null;
  hasTransferVoucher?: string | null;
  hasVehicleCertOrig?: string | null;
  hasVehicleCertCopy?: string | null;
};

export type ViewLitigationInfoClaimInfo = {
  advocateTime?: string | null;
  advocateResultTime?: string | null;
  collDocTime?: string | null;
  fee2MyAccountTime?: string | null;
  fee2SystemTime?: string | null;
  advocateResult?: string | null;
};

export type ViewLitigationInfoFirstTrialInfo = {
  appointArbitration?: string | null;
  caseNbrFst?: string | null;
  docs2CourtTime?: string | null;
  arbitrationMoney?: string | null;
  arbitrationPrincipal?: string | null;
  arbitrationInterest?: string | null;
  arbitrationPenalty?: string | null;
  arbitrationFee?: string | null;
  caseDataTime?: string | null;
  caseAcceptedTime?: string | null;
  courtOpentimeFst?: string | null;
  courtOpenAddressFst?: string | null;
  courtOpentimeFst2?: string | null;
  courtOpenAddressFst2?: string | null;
  judgmentTime?: string | null;
  adjustTime?: string | null;
  otherArbitrationTime?: string | null;
  judgmentResult?: string | null;
  adjustResult?: string | null;
  otherArbitrationResult?: string | null;
  adjustFinalPaymentTime?: string | null;
  adjustFirstPaymentTime?: string | null;
  fileEffectTime?: string | null;
  fileSignedTime?: string | null;
  arbitrationResultFst?: string | null;
};

export type ViewLitigationInfoSecondTrialInfo = {
  caseNbrSec?: string | null;
  appellor?: string | null;
  appellatePetitionSubmitedTime?: string | null;
  appellatePetitionReceivedTime?: string | null;
  courtOpentimeSec?: string | null;
  courtOpenAddressSec?: string | null;
  courtOpentimeSec2?: string | null;
  courtOpenAddressSec2?: string | null;
  fileEffectTimeSec?: string | null;
  fileSignedTimeSec?: string | null;
  arbitrationResultSec?: string | null;
};

export type ViewLitigationInfoRetrialInfo = {
  caseNbrRetrial?: string | null;
  retrialAppellor?: string | null;
  retrialAppellatePetitionSubmitedTime?: string | null;
  feeReturnedAfterJudgment?: string | null;
  feeReturnedDoc2CourtTime?: string | null;
  fee2AccountTime?: string | null;
  courtOpentimeRetrial?: string | null;
  courtOpenAddressRetrial?: string | null;
  courtOpentimeRetrial2?: string | null;
  courtOpenAddressRetrial2?: string | null;
  fileEffectTimeRetrial?: string | null;
  fileSignedTimeRetrial?: string | null;
  arbitrationResultRetrial?: string | null;
};

export type ViewLitigationInfoAwardInfo = {
  abamMyNoteFee?: string | null;
  abamMyEvaluateFee?: string | null;
  abamMyJudgementFee?: string | null;
  abamMyAPF?: string | null;
  abamMyHoldFee?: string | null;
  abamMyOtherFee?: string | null;
  abamMyExecuteFee?: string | null;
  abamMyWinFee?: string | null;
};

export type ViewLitigationInfoPropertyPreservationInfo = {
  applyPropertyProtectTime?: string | null;
  propertyProtectType?: string | null;
  takePropertyProtectTime?: string | null;
  applyPropertyProtectStatus?: string | null;
  propertyProtectCarUnderControl?: string | null;
  propertyProtectStartTime?: string | null;
  propertyProtectEndTime?: string | null;
};

export type ViewLitigationInfoExecutionInfo = {
  executeCaseNbr?: string | null;
  executeMoney2AccountTime?: string | null;
  executeArbitrationForceTime?: string | null;
  executeJudgementTime?: string | null;
  executeAdjustPaymentTime?: string | null;
  executePayment2BorrowerAccountTime?: string | null;
  executeAdjustContent?: string | null;
  executeResult?: string | null;
};

export type ViewLitigationInfoPaymentInfo = {
  paymentTime?: string | null;
  paymentAmount?: string | null;
  paymentReturnDays?: string | null;
};

export type ViewLitigationInfoOperatorInfo = {
  operatorLawyerName?: string | null;
  operatorLawyerTel?: string | null;
  operatorLawyerAssistantName?: string | null;
  operatorLawyerAssistantTel?: string | null;
  operatorSpecialistName?: string | null;
  operatorSpecialistTel?: string | null;
  operatorNote?: string | null;
};

export type ViewLitigationInfoFeeRow = {
  feeType?: string | null;
  feeAmount?: string | null;
  feeDate?: string | null;
  paymentUser?: string | null;
  invoiceReimbursementStatus?: string | null;
  enterUserId?: string | null;
};

export type ViewLitigationInfoEstimateRow = {
  orgName?: string | null;
  agencyProperty?: string | null;
  orgAddress?: string | null;
  linkman?: string | null;
  phone?: string | null;
  estimateTime?: string | null;
  estimateAmount?: string | null;
  enterUserId?: string | null;
  enterTime?: string | null;
};

export type ViewLitigationInfoCourtRow = {
  courtName?: string | null;
  courtType?: string | null;
  justice?: string | null;
  phone?: string | null;
  courtAddress?: string | null;
  city?: string | null;
  district?: string | null;
  enterUserId?: string | null;
  enterTime?: string | null;
};

export type ViewLitigationInfoTabDto = {
  basicInfo: ViewLitigationInfoBasicInfo;
  claimInfo: ViewLitigationInfoClaimInfo;
  firstTrialInfo: ViewLitigationInfoFirstTrialInfo;
  secondTrialInfo: ViewLitigationInfoSecondTrialInfo;
  retrialInfo: ViewLitigationInfoRetrialInfo;
  awardInfo: ViewLitigationInfoAwardInfo;
  propertyPreservationInfo: ViewLitigationInfoPropertyPreservationInfo;
  executionInfo: ViewLitigationInfoExecutionInfo;
  paymentInfo: ViewLitigationInfoPaymentInfo;
  operatorInfo: ViewLitigationInfoOperatorInfo;
  fees: ViewLitigationInfoFeeRow[];
  estimates: ViewLitigationInfoEstimateRow[];
  courts: ViewLitigationInfoCourtRow[];
};
