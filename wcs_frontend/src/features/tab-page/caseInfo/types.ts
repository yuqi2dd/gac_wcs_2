export type CaseInfoLabelValue = {
  label: string;
  value?: string | null;
  sensitiveType?: string | null;
};

export type CaseInfoHeader = {
  caseId?: string | null;
  contractId?: string | null;
  contractNo?: string | null;
  applicationNo?: string | null;
  productName?: string | null;
  jlFlag?: string | null;
  jointBank?: string | null;
  jointPercent?: string | null;
  vpsShow?: string | null;
  outsourceFlag?: string | null;
  canViewCbis?: string | null;
};

export type CaseInfoContactItem = {
  contactType?: string | null;
  contactCode?: string | null;
  value?: string | null;
  areaCode?: string | null;
  kind?: string | null;
  memo?: string | null;
  sensitiveType?: string | null;
};

export type CaseInfoContactGroup = {
  role?: string | null;
  customerName?: string | null;
  gender?: string | null;
  contacts: CaseInfoContactItem[];
};

export type CaseInfoCustomer = {
  customerName?: string | null;
  idType?: string | null;
  idNo?: string | null;
  occupation?: string | null;
  unit?: string | null;
  fiveLevel?: string | null;
  cbisIdType?: string | null;
  canViewCbis?: string | null;
};

export type CaseInfoOtherPhone = {
  role?: string | null;
  name?: string | null;
  phoneType?: string | null;
  areaNo?: string | null;
  phoneNo?: string | null;
};

export type CaseInfoBankAccount = {
  customerName?: string | null;
  accountNo?: string | null;
  executeDate?: string | null;
  bankName?: string | null;
  branchName?: string | null;
};

export type CaseInfoParallelTask = {
  taskCategoryName?: string | null;
  positionName?: string | null;
  userId?: string | null;
};

export type CaseInfoScriptTemplate = {
  templateName?: string | null;
  content?: string | null;
};

export type CaseInfoDisabledAction = {
  action: string;
  label: string;
  reason?: string | null;
};

export type CaseInfoTabDto = {
  header?: CaseInfoHeader | null;
  contactGroups: CaseInfoContactGroup[];
  customers: CaseInfoCustomer[];
  otherPhones: CaseInfoOtherPhone[];
  overdueInfo: CaseInfoLabelValue[];
  strawBuyerInfo: CaseInfoLabelValue[];
  contractInfo: CaseInfoLabelValue[];
  assetInfo: CaseInfoLabelValue[];
  bankAccounts: CaseInfoBankAccount[];
  parallelTasks: CaseInfoParallelTask[];
  scripts: CaseInfoScriptTemplate[];
  disabledActions: CaseInfoDisabledAction[];
};
