export type ContractQueryOperator = '=' | 'like' | 'in';

export type ContractQueryRequest = {
  page?: number;
  size?: number;
  orderBy?: string;
  orderSort?: 'asc' | 'desc';
  contractNo?: string;
  contractNoOperator?: ContractQueryOperator;
  businessPartnerName?: string;
  businessPartnerNameOperator?: ContractQueryOperator;
  phoneNbr?: string;
  phoneNbrOperator?: ContractQueryOperator;
  vehicleRegNbr?: string;
  vehicleRegNbrOperator?: ContractQueryOperator;
  businessPartnerNbr?: string;
  businessPartnerNbrOperator?: ContractQueryOperator;
  dealerNme?: string;
  dealerNmeOperator?: ContractQueryOperator;
  absFlag?: string;
  cityCde?: string;
  proposalNbr?: string;
  proposalNbrOperator?: ContractQueryOperator;
  idCardCde?: string;
};

export type ContractQueryRow = {
  contractId: string;
  contractNo?: string | null;
  businessPartnerName?: string | null;
  requestStatusDesc?: string | null;
  financialProductName?: string | null;
  outsourceFlag?: string | null;
  absFlag?: string | null;
  writeOffFlag?: string | null;
};

export type ContractQueryResponse = {
  list: ContractQueryRow[];
  total: number;
  page: number;
  size: number;
};

export type ContractQueryOption = {
  value: string;
  label: string;
};

export type ContractQueryOptionsResponse = {
  options: Record<string, ContractQueryOption[]>;
};

export type BatchDesensitizationResponse = {
  successCount: number;
  failCount: number;
  failMessages?: string[] | null;
};

export type ContractDetailSummary = {
  contractId: string;
  contractNo?: string | null;
  contractStatus?: string | null;
  financialProductName?: string | null;
  contractStartDate?: string | null;
  contractEndDate?: string | null;
  contractCreationDate?: string | null;
  financedAmt?: string | null;
  contractTerm?: string | null;
  cashDepositPct?: string | null;
  interestRate?: string | null;
  residualTotalAmt?: string | null;
  settledAmt?: string | null;
  overdueAmt?: string | null;
  rentalAmt?: string | null;
  overdueInterest?: string | null;
  odPenalty?: string | null;
  paymentDD?: string | null;
  totalOdAmt?: string | null;
  lastPayment?: string | null;
  lastPayDate?: string | null;
  overdueDd?: string | null;
  currentTermOverdueDays?: string | null;
  stateName?: string | null;
  cityName?: string | null;
};

export type PaymentAccountRow = {
  repaymentPerson?: string | null;
  accountNo?: string | null;
  bankName?: string | null;
  branchName?: string | null;
};

export type ContractDetailResponse = {
  summary: ContractDetailSummary;
  paymentAccounts: PaymentAccountRow[];
};
