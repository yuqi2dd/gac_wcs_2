export type CaseQueryOperator = '=' | 'like' | 'in' | '<=' | '>=';

export type CaseQueryRequest = {
  page?: number;
  size?: number;
  orderBy?: string;
  orderSort?: 'asc' | 'desc';
  contractNo?: string;
  contractNoOperator?: CaseQueryOperator;
  businessPartnerName?: string;
  businessPartnerNameOperator?: CaseQueryOperator;
  phoneNbr?: string;
  phoneNbrOperator?: CaseQueryOperator;
  vehicleRegNbr?: string;
  vehicleRegNbrOperator?: CaseQueryOperator;
  businessPartnerNbr?: string;
  businessPartnerNbrOperator?: CaseQueryOperator;
  dealerNme?: string;
  dealerNmeOperator?: CaseQueryOperator;
  absFlag?: string;
  requestStatusCde?: string;
  etStatus?: string;
  restructureStatus?: string;
  ptpResult?: string;
  unPaidRentals?: string;
  rentalTerms?: string;
  paymentDD?: string;
  paymentDDOperator?: CaseQueryOperator;
  overdueDD?: string;
  overdueDDOperator?: CaseQueryOperator;
  overdueDD1?: string;
  overdueDD1Operator?: CaseQueryOperator;
  regionCde?: string;
  stateNme?: string;
  stateNmeOperator?: CaseQueryOperator;
  signJurisdictionFlag?: string;
  residuePrincipalAmt?: string;
  residuePrincipalAmtOperator?: CaseQueryOperator;
  buildingNme?: string;
  buildingNmeOperator?: CaseQueryOperator;
  userId?: string;
  reasonCode?: string;
};

export type CaseQueryRow = {
  caseId: string;
  contractId?: string | null;
  businessPartnerName?: string | null;
  contractNo?: string | null;
  jlFlag?: string | null;
  overdueDD?: string | null;
  totalOdAmt?: string | null;
  cityNme?: string | null;
  lastCollectionCode?: string | null;
  ptpResult?: string | null;
  requestStatusDsc?: string | null;
  balloonRestructureStatus?: string | null;
  outsourceFlag?: string | null;
  absFlag?: string | null;
  writeOffFlag?: string | null;
  lastArchiveRestoreFlag?: string | null;
};

export type CaseQueryResponse = {
  list: CaseQueryRow[];
  total: number;
  page: number;
  size: number;
};

export type CaseQueryOption = {
  value: string;
  label: string;
};

export type CaseQueryOptionsResponse = {
  options: Record<string, CaseQueryOption[]>;
};

export type CaseRestoreRequest = {
  caseId: string;
  contractNo?: string | null;
  contractId?: string | null;
};

export type CaseRestoreResponse = {
  caseId: string;
  status: string;
};

export type BatchDesensitizationResponse = {
  successCount: number;
  failCount: number;
  failMessages?: string[] | null;
};
