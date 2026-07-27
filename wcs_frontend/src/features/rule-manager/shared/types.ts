export type RuleSetTypeListItem = {
  seq: string;
  ruleSetName: string;
  version?: string;
  description?: string;
  descriptionEn?: string;
  status?: string;
};

export type RuleSetTableItem = {
  key: string;
  name: string;
  seq: string;
  status?: string;
};

export type RuleAttribute = {
  attr: string;
  note?: string;
  enumKey?: string;
  entityAlias?: string;
  entityNote?: string;
  paramType?: string;
  paramTypeLabel?: string;
  unit?: string;
};

export type RuleResultDef = {
  key: string;
  seq: string;
  note?: string;
  script?: string;
  unit?: string;
  enumKey?: string;
};

export type RuleSetDetail = {
  ruleType: string;
  ruleKey?: string;
  ruleSetName: string;
  description?: string;
  version?: string;
  status?: string;
  deployMethod?: string;
  deployTime?: string;
  preDeployTime?: string;
  modifyUser?: string;
  modifyTime?: string;
  approveUser?: string;
  approveTime?: string;
  attributes?: RuleAttribute[];
  resultDefs?: RuleResultDef[];
  tables: RuleSetTableItem[];
};

export type ConditionColumn = {
  key: string;
  seq: string;
  attributeKey?: string;
  note?: string;
  enumKey?: string;
  paramType?: string;
  paramTypeLabel?: string;
  unit?: string;
};

export type ResultColumn = {
  key: string;
  seq: string;
  note?: string;
  enumKey?: string;
};

export type DecisionTableRow = {
  key: string;
  seq: string;
  statusCode?: string;
  conditionValues: string[];
  conditionDisplays: string[];
  operatorKeys: string[];
  resultValues: string[];
  resultDisplays?: string[];
};

export type DecisionTable = {
  ruleType: string;
  tableKey: string;
  tableName: string;
  tableNote?: string;
  status?: string;
  /** 规则集状态，编辑后用于同步详情区 */
  ruleSetStatus?: string;
  conditionColumns: ConditionColumn[];
  resultColumns: ResultColumn[];
  rows: DecisionTableRow[];
};

export type RuleScript = {
  content: string;
  htmlContent?: string;
  checkResult: string;
};

export type RuleSetHistoryItem = {
  ruleKey: string;
  modifyUser?: string;
  modifyTime?: string;
  approveUser?: string;
  approveTime?: string;
  deployMethod?: string;
  deployTime?: string;
};

export type OperatorOption = {
  key: string;
  note: string;
  noParams?: boolean;
  paramType?: string;
};

export type EnumOption = {
  id: string;
  label: string;
};
