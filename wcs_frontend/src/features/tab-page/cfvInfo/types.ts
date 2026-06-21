export type CfvInfoOptionItem = {
  value: string;
  label: string;
};

export type CfvInfoSummary = {
  cfvUserName?: string | null;
  borrowerName?: string | null;
  contractNo?: string | null;
  hasCoApplicant?: boolean | null;
  hasGuarantor?: boolean | null;
  allocationDate?: string | null;
};

export type CfvInfoFormData = {
  odAmountWhenAlloc?: number | null;
  odDaysWhenAlloc?: number | null;
  custMobileVerifyRslt?: string | null;
  custHmPhoneVerifyRslt?: string | null;
  custWkPhoneVerifyRslt?: string | null;
  coAplcMobileVerifyRslt?: string | null;
  coAplcHmPhoneVerifyRslt?: string | null;
  coAplcWkPhoneVerifyRslt?: string | null;
  guarantorMobileVerifyRslt?: string | null;
  guarantorHmPhoneVerifyRslt?: string | null;
  guarantorWkPhoneVerifyRslt?: string | null;
  parentMobileVerifyRslt?: string | null;
  parentHmPhoneVerifyRslt?: string | null;
  parentWkPhoneVerifyRslt?: string | null;
  otherMobilesVerifyRslt?: string | null;
  otherHmPhoneVerifyRslt?: string | null;
  otherWkPhoneVerifyRslt?: string | null;
  addtnlStatusOnGmap?: string | null;
  custAddrConfirmedOnPhone?: string | null;
  custAddrConfirmedOnCfv?: string | null;
  custLivesInTheAddr?: string | null;
  metCustAtTheAddr?: string | null;
  custLivedInTheAddr?: string | null;
  aplcWkAddrConfirmedOnCfv?: string | null;
  coAplcWkAddrCfmOnCfv?: string | null;
  aplcParentHmAddrCollected?: string | null;
  aplcParentWkAddrCollected?: string | null;
  coAplcParentHmAddrClct?: string | null;
  coAplcParentWkAddrClct?: string | null;
  guarantorHmAddrConfirmed?: string | null;
  guarantorWkAddrConfirmed?: string | null;
  guarantorContacted?: string | null;
  otherContactsHmAddrClct?: string | null;
  otherContactsWkAddrClct?: string | null;
  addrOtherInfo?: string | null;
  maritalStatus?: string | null;
  peopleInFamily?: number | null;
  customerSituation?: string | null;
  aplcSalary?: number | null;
  coAplcSalary?: number | null;
  housingStatus?: string | null;
  monthlyOutgo4OtherLoan?: number | null;
  monthlyAvaiIncome?: number | null;
  monthlyOutgo4Gsafc?: number | null;
  custType4PhPtp?: string | null;
  custPtpOnPhone?: string | null;
  custType4CfvPtp?: string | null;
  custPtpOnCfv?: string | null;
  custRefusedToPay?: string | null;
  ptpDueDate?: string | null;
  ptpAmount?: number | null;
  carAtHmAddr?: string | null;
  carAtWkAddr?: string | null;
  carIsInHandOfDebtor?: string | null;
  carSituation?: string | null;
  days3rdPartyCtrlCar?: number | null;
  cfvLocatedCar?: string | null;
  cfvCfmStickGps?: string | null;
  cfvConfirmedCarLctn?: string | null;
  cfvConfirmedCarKcode?: string | null;
  timeLocatedCar?: string | null;
  custCarEvaluation?: string | null;
  cfvCarEvaluation?: string | null;
  custReasonOfNotPay?: string | null;
  cfvReasonOfNotPay?: string | null;
  detailOfNotPay?: string | null;
  signedAgrChgJrdtn?: string | null;
  fraudFlag?: string | null;
  fraudType?: string | null;
  fraudObjects?: string[] | null;
  borrowerWkUnitFake?: string | null;
  fakeAddrInAplcnForm?: string | null;
  confidenceLevel?: string | null;
  emergencyLevel?: string | null;
};

export type CfvInfoRecordRow = {
  cfvRecordId: string;
  contactedBfVisit?: string | null;
  contactedBfVisitLabel?: string | null;
  visitDate?: string | null;
  visitType?: string | null;
  visitTypeLabel?: string | null;
  odAmountWhenVisit?: number | null;
  nextAction?: string | null;
  nextActionLabel?: string | null;
  detailOfNextAction?: string | null;
  nextReviewDate?: string | null;
};

export type CfvInfoTabDto = {
  readonly: boolean;
  warningMessage?: string | null;
  summary?: CfvInfoSummary | null;
  form?: CfvInfoFormData | null;
  options?: Record<string, CfvInfoOptionItem[] | undefined> | null;
  records?: CfvInfoRecordRow[] | null;
};

export type CfvInfoSavePayload = CfvInfoFormData & {
  caseId: string;
};

export type CfvInfoRecordSavePayload = {
  caseId: string;
  contactedBfVisit: string;
  visitDate: string;
  visitType: string;
  odAmountWhenVisit?: number | null;
  nextAction: string;
  detailOfNextAction?: string | null;
  nextReviewDate: string;
};
