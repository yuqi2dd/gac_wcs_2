import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';

export interface RuleEditTableConfig {
  tableName: string;
  ruleKey: string;
  ruleType: string;
  showAddPanel: boolean;
  showEditPanel: boolean;
  scrollPosition: number;
}

export const DEFAULT_RULE_EDIT_TABLE_CONFIG: Partial<RuleEditTableConfig> = {
  showAddPanel: false,
  showEditPanel: false,
  scrollPosition: 120
};

export const ruleEditTableConfig: AntTableConfig = {
  headers: [],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  loading: false,
  pageIndex: 1,
  pageSize: 10
};
