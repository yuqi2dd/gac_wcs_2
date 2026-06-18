export type CaseInfoRuntimeParams = {
  caseId?: string | null;
  taskId?: string | null;
  taskCategoryId?: string | null;
  contractNo?: string | null;
  isCaseView?: string | null;
};

export type CaseInfoSummary = {
  caseId?: string | null;
  taskId?: string | null;
  taskCategoryId?: string | null;
  contractId?: string | null;
  contractNo?: string | null;
  proposalNo?: string | null;
  borrowerName?: string | null;
  idType?: string | null;
  idNumber?: string | null;
  gender?: string | null;
  unitName?: string | null;
  productGroup?: string | null;
  jointLoanFlag?: string | null;
  jointBank?: string | null;
  jointFinanceSharePercent?: string | null;
  currentRentalId?: string | null;
};

export type CaseInfoContact = {
  roleCode?: string | null;
  roleName?: string | null;
  customerName?: string | null;
  gender?: string | null;
  contactKind?: string | null;
  contactType?: string | null;
  contactValue?: string | null;
  areaCode?: string | null;
  memo?: string | null;
  phone: boolean;
};

export type CaseInfoCustomer = {
  roleCode?: string | null;
  roleName?: string | null;
  customerName?: string | null;
  gender?: string | null;
  idType?: string | null;
  idNumber?: string | null;
  occupation?: string | null;
  unitName?: string | null;
  loanClassification?: string | null;
  cbisVisible: boolean;
};

export type CaseInfoKeyValue = {
  label: string;
  value?: string | null;
  highlight?: boolean;
};

export type CaseInfoOtherContact = {
  role?: string | null;
  name?: string | null;
  phoneType?: string | null;
  areaCode?: string | null;
  phoneNumber?: string | null;
};

export type CaseInfoStrawBuyer = {
  strawBuyerFlag?: string | null;
  strawBuyerName?: string | null;
  idNumber?: string | null;
  contactPhone?: string | null;
  residentialAddress?: string | null;
  workAddress?: string | null;
  unitAddress?: string | null;
};

export type CaseInfoAccount = {
  payerName?: string | null;
  accountNumber?: string | null;
  bankName?: string | null;
  branchName?: string | null;
  executeDate?: string | null;
};

export type CaseInfoParallelTask = {
  taskCategory?: string | null;
  positionName?: string | null;
  userId?: string | null;
};

export type CaseInfoCollectionScript = {
  templateId?: string | null;
  templateName?: string | null;
  content?: string | null;
};

export type CaseInfoVirtualAccount = {
  accountNo?: string | null;
  accountBankName?: string | null;
  status?: string | null;
  loaded: boolean;
};

export type CaseInfoPermissions = {
  canSaveTelMemo: boolean;
  canQueryVirtualAccount: boolean;
  canViewCbis: boolean;
};

export type CaseInfoDetail = {
  summary?: CaseInfoSummary | null;
  contacts: CaseInfoContact[];
  customers: CaseInfoCustomer[];
  otherContacts: CaseInfoOtherContact[];
  overdueInfo: CaseInfoKeyValue[];
  contractInfo: CaseInfoKeyValue[];
  strawBuyer?: CaseInfoStrawBuyer | null;
  assetInfo: CaseInfoKeyValue[];
  dealerInfo: CaseInfoKeyValue[];
  caseFlags: CaseInfoKeyValue[];
  paymentAccounts: CaseInfoAccount[];
  parallelTasks: CaseInfoParallelTask[];
  collectionScripts: CaseInfoCollectionScript[];
  virtualAccount?: CaseInfoVirtualAccount | null;
  permissions: CaseInfoPermissions;
};
