export type ConditionDef = {
  name: string;
  columnName: string;
  label: string;
  type: string;
  required: boolean;
  singleLength: string;
  operators: string[];
};

export type ResultOption = {
  value: string;
  label: string;
};

export type ConditionColumnView = {
  columnName: string;
  columnOperator: string;
  columnValue: string;
  columnType: string;
};

export type DataSelectorRowListItem = {
  rowId: string;
  rowResult: string;
  rowResultName: string;
  obType: string;
  columns: Record<string, ConditionColumnView>;
};

export type DataSelectorListResponse = {
  tableId: string;
  tableName: string;
  tableType: string;
  conditionDefs: ConditionDef[];
  rows: DataSelectorRowListItem[];
};

export type DataSelectorRowDetail = {
  tableId: string;
  tableName: string;
  tableType: string;
  rowId: string;
  rowResult: string;
  rowResultName: string;
  obType: string;
  conditionDefs: ConditionDef[];
  columns: Record<string, ConditionColumnView>;
  resultOptions: ResultOption[];
};

export type ConditionColumnInput = {
  name: string;
  operator: string;
  value: string;
};

export type DataSelectorSaveRequest = {
  resultId: string;
  resultName: string;
  conditions: ConditionColumnInput[];
};

/** 页面配置：短信/信函仅 apiPrefix 与标题不同。 */
export type DataSelectorPageConfig = {
  title: string;
  apiPrefix: string;
};
