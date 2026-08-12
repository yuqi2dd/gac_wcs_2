export type LitigationQueryOperator = '=' | 'like' | 'in';

export type LitigationQueryRequest = {
  page?: number;
  size?: number;
  orderBy?: string;
  orderSort?: 'asc' | 'desc';
  courtName?: string;
  courtNameOperator?: LitigationQueryOperator;
  caseAcceptedTime?: string;
  courtOpentimeFst?: string;
  businessPartnerName?: string;
  businessPartnerNameOperator?: LitigationQueryOperator;
  contractNo?: string;
  regionCde?: string;
  stateNme?: string;
  stateNmeOperator?: LitigationQueryOperator;
  cityNme?: string;
  cityNmeOperator?: LitigationQueryOperator;
  lawsuitSn?: string;
  lawsuitSnOperator?: LitigationQueryOperator;
  caseNbrFst?: string;
  caseNbrFstOperator?: LitigationQueryOperator;
  proposalNbr?: string;
  proposalNbrOperator?: LitigationQueryOperator;
  businessPartnerNbr?: string;
  businessPartnerNbrOperator?: LitigationQueryOperator;
  agentName?: string;
  agentNameOperator?: LitigationQueryOperator;
  operatorLawyerName?: string;
  operatorLawyerNameOperator?: LitigationQueryOperator;
  propertyTypeCde?: string;
  signJurisdictionFlag?: string;
  residueTotalAmt?: string;
  litigaStatus?: string;
};

export type LitigationQueryRow = {
  caseId: string;
  contractId?: string | null;
  businessPartnerName?: string | null;
  overdueDD?: string | null;
  totalOdAmt?: string | null;
  regionName?: string | null;
  cityNme?: string | null;
  contractNo?: string | null;
  writeOffFlag?: string | null;
  repossStatus?: string | null;
  courtType?: string | null;
  courtName?: string | null;
  lawStep?: string | null;
};

export type LitigationQueryResponse = {
  list: LitigationQueryRow[];
  total: number;
  page: number;
  size: number;
};

export type LitigationQueryOption = {
  value: string;
  label: string;
};

export type LitigationQueryOptionsResponse = {
  options: Record<string, LitigationQueryOption[]>;
};
