export type WriteoffRepaymentBasicInfo = {
  contractNo?: string | null;
  applyPrincipal?: string | null;
  applyInterest?: string | null;
  applyCharge?: string | null;
  applyPenalty?: string | null;
  totalWriteoffAmt?: string | null;
  currentSettlementAmt?: string | null;
  cmsWriteoffDate?: string | null;
  cmsPackagePrincipal?: string | null;
  cmsPackageInterest?: string | null;
  cmsPackageCharge?: string | null;
  packagePrincipal?: string | null;
  packageInterest?: string | null;
  packageCharge?: string | null;
  wcsInterest?: string | null;
  wcsCharge?: string | null;
  ncaWriteoffFlag?: string | null;
  applyDate?: string | null;
  approvedDate?: string | null;
  interestRate?: string | null;
  writeoffStatus?: string | null;
  wcsApproveMemo?: string | null;
  cmsWriteoffMemo?: string | null;
  litigationFee?: string | null;
  afterWriteoffRepossessionFees?: string | null;
  maxAmount?: string | null;
};

export type WriteoffRepaymentRecord = {
  entryId?: string | null;
  repaymentAmt?: string | null;
  deductPackagePrincipal?: string | null;
  deductPackageInterest?: string | null;
  deductWcsInterest?: string | null;
  repaymentPerson?: string | null;
  entryTime?: string | null;
  entryPerson?: string | null;
  postedFlag?: string | null;
  gobackUser?: string | null;
  gobackTime?: string | null;
  gobackStatus?: string | null;
  highlighted?: boolean;
};

export type WriteoffRepaymentTotals = {
  totalRepaymentAmt?: string | null;
  totalDeductPackagePrincipal?: string | null;
  totalDeductPackageInterest?: string | null;
  totalDeductWcsInterest?: string | null;
};

export type WriteoffRepaymentInterestHistoryRow = {
  packagePrincipal?: string | null;
  packageInterest?: string | null;
  packageCharge?: string | null;
  wcsInterest?: string | null;
  wcsDate?: string | null;
};

export type WriteoffRepaymentTabDto = {
  basicInfo?: WriteoffRepaymentBasicInfo | null;
  repaymentRecords: WriteoffRepaymentRecord[];
  repaymentTotals?: WriteoffRepaymentTotals | null;
  interestHistory: WriteoffRepaymentInterestHistoryRow[];
};
