export type RepossHandleInfoOption = {
  value: string;
  label: string;
};

export type RepossHandleInfoBasicInfo = {
  customerName?: string | null;
  contractNo?: string | null;
  financedAmt?: string | null;
  cashDepositAmt?: string | null;
  cashDepositPct?: string | null;
  rentalTerms?: string | null;
  paidTerms?: string | null;
  totalPrincipalOut?: string | null;
  debtInt?: string | null;
  etPenaltyEt?: string | null;
  earlyPayoutCharges?: string | null;
  chargeAmt?: string | null;
  litigationFee?: string | null;
  residueTotalAmt?: string | null;
  occupation?: string | null;
};

export type RepossEntryForm = {
  caseId: string;
  vehicleRegNbr?: string | null;
  carStyle?: string | null;
  vinNbr?: string | null;
  color?: string | null;
  carInfoMainId?: string | null;
  carEngineNbr?: string | null;
  carSource?: string | null;
  signDate?: string | null;
  keliometer?: string | null;
  carPrice?: string | null;
  idType?: string | null;
  quantityKey?: string | null;
  keyManager?: string | null;
  keyManagerPhone?: string | null;
  parkingFees?: string | null;
  repossPerson?: string | null;
  parkingLocation?: string | null;
  parkingCity?: string | null;
  parkingStationPro?: string | null;
  parkingStationInfo?: string | null;
  repossDate?: string | null;
  repossDays?: string | null;
  carSituation?: string | null;
  custRemainGoods?: string | null;
};

export type RepossProcessForm = {
  caseId: string;
  collectionPart?: string | null;
  collectionPartInfo?: string | null;
  repossInfoOperator?: string | null;
  clinchPrice?: string | null;
  highestPrice?: string | null;
  carSellTime?: string | null;
  sellVehicleDays?: string | null;
  daysFromStandardSell?: string | null;
  carHandleMode?: string | null;
  carPutTime?: string | null;
  dischargeMode?: string | null;
  buyerName?: string | null;
  buyerPhone?: string | null;
  buyerId?: string | null;
  buyerWorkUnit?: string | null;
  reduceFees?: string | null;
  reduceInt?: string | null;
  writeOffInt?: string | null;
  writeOffBalance?: string | null;
  distanceAmt?: string | null;
  isSeal?: string | null;
  handoverWish?: string | null;
  signContract?: string | null;
  debtExpect?: string | null;
  sellDebtAgio?: string | null;
  sealPartInfo?: string | null;
  violateRegulationInfo?: string | null;
  estimateValue?: string | null;
};

export type RepossPutForm = {
  caseId: string;
  takerName?: string | null;
  takerId?: string | null;
  takerPhone?: string | null;
  approver?: string | null;
  stopStation?: string | null;
  vehicleKeyQuantity?: string | null;
  keyStation?: string | null;
  vehicleColor?: string | null;
  kilometer?: string | null;
  vehicleSituation?: string | null;
  signContract?: string | null;
  violateRegulationInfo?: string | null;
};

export type RepossHandleInfoSummary = {
  redBookPrice?: string | null;
  averageEstimate?: string | null;
  distanceAmt?: string | null;
  distancePercent?: string | null;
};

export type EstimateRow = {
  estimateId: string;
  assessCompany?: string | null;
  assessPrice?: string | null;
  estimateDate?: string | null;
  assessRecord?: string | null;
  assessMode?: string | null;
};

export type BuyerPriceRow = {
  buyerPriceId: string;
  buyerName?: string | null;
  buyerPrice?: string | null;
  buyerPhone?: string | null;
  buyerPriceDate?: string | null;
  buyerPriceMode?: string | null;
  buyerPriceModeLabel?: string | null;
};

export type MemoRow = {
  repossMemoId: string;
  memoContent?: string | null;
  createTime?: string | null;
  operator?: string | null;
};

export type AttachmentRow = {
  atmtId: string;
  atmtType?: string | null;
  atmtTypeName?: string | null;
  realName?: string | null;
  uploadUserId?: string | null;
  uploadPosition?: string | null;
  uploadTime?: string | null;
};

export type RepossHandleInfoOptions = {
  carSourceOptions: RepossHandleInfoOption[];
  idTypeOptions: RepossHandleInfoOption[];
  parkingStationProOptions: RepossHandleInfoOption[];
  carHandleModeOptions: RepossHandleInfoOption[];
  assessModeOptions: RepossHandleInfoOption[];
  buyerPriceModeOptions: RepossHandleInfoOption[];
  assessCompanyOptions: RepossHandleInfoOption[];
  attachmentTypeOptions: RepossHandleInfoOption[];
  booleanOptions: RepossHandleInfoOption[];
};

export type RepossHandleInfoTabDto = {
  basicInfo: RepossHandleInfoBasicInfo;
  repossEntry: RepossEntryForm;
  repossProcess: RepossProcessForm;
  repossPut: RepossPutForm;
  summary: RepossHandleInfoSummary;
  estimates: EstimateRow[];
  buyerPrices: BuyerPriceRow[];
  memos: MemoRow[];
  attachments: AttachmentRow[];
  editable: boolean;
  options: RepossHandleInfoOptions;
};

export type SaveEstimateRequest = {
  caseId: string;
  assessCompany: string;
  assessPrice?: string;
  estimateDate?: string;
  assessRecord?: string;
  assessMode?: string;
};

export type SaveBuyerPriceRequest = {
  caseId: string;
  buyerName: string;
  buyerPrice?: string;
  buyerPhone?: string;
  buyerPriceDate?: string;
  buyerPriceMode?: string;
};

export type SaveMemoRequest = {
  caseId: string;
  repossMemo: string;
};
