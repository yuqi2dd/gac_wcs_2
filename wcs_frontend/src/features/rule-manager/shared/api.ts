import { getApi, postApi } from '@/shared/http';
import { request } from '@umijs/max';
import type {
  DecisionTable,
  EnumOption,
  OperatorOption,
  RuleAttribute,
  RuleScript,
  RuleSetDetail,
  RuleSetHistoryItem,
  RuleSetTypeListItem,
} from './types';

const QUERY = '/rule-manager/rule-query';
const MAINTAIN = '/rule-manager/rule-maintain';
const APPROVE = '/rule-manager/rule-approve';

/** 规则查询 */
export const queryRuleList = () => getApi<RuleSetTypeListItem[]>(`${QUERY}/list`);
export const queryRuleDetail = (ruleType: string) =>
  getApi<RuleSetDetail>(`${QUERY}/detail`, { params: { ruleType } });
export const queryRuleTable = (ruleType: string, tableKey: string) =>
  getApi<DecisionTable>(`${QUERY}/table`, { params: { ruleType, tableKey } });

export const exportRuleSet = async (ruleType: string) => {
  const blob = await request<Blob>(`${QUERY}/export`, {
    method: 'GET',
    params: { ruleType },
    responseType: 'blob',
    getResponse: false,
  });
  return blob as Blob;
};

/** 规则维护 */
export const maintainList = () => getApi<RuleSetTypeListItem[]>(`${MAINTAIN}/list`);
export const maintainOpenEdit = (ruleType: string) =>
  postApi<RuleSetDetail>(`${MAINTAIN}/open-edit`, { ruleType });
export const maintainOpenHistoryEdit = (ruleType: string, ruleKey: string) =>
  postApi<RuleSetDetail>(`${MAINTAIN}/open-history-edit`, { ruleType, ruleKey });
export const maintainReset = (ruleType: string) =>
  postApi<void>(`${MAINTAIN}/reset`, { ruleType });
export const maintainDetail = (ruleType: string) =>
  getApi<RuleSetDetail>(`${MAINTAIN}/detail`, { params: { ruleType } });
export const maintainTable = (ruleType: string, tableKey: string) =>
  getApi<DecisionTable>(`${MAINTAIN}/table`, { params: { ruleType, tableKey } });
export const maintainCreateTable = (ruleType: string, tableName: string) =>
  postApi<RuleSetDetail>(`${MAINTAIN}/create-table`, { ruleType, tableName });
export const maintainRemoveTable = (ruleType: string, tableKey: string) =>
  postApi<RuleSetDetail>(`${MAINTAIN}/remove-table`, { ruleType, tableKey });
export const maintainModifyTableName = (
  ruleType: string,
  tableKey: string,
  tableName: string,
) =>
  postApi<RuleSetDetail>(`${MAINTAIN}/modify-table-name`, {
    ruleType,
    tableKey,
    tableName,
  });
export const maintainAddConditionDef = (payload: {
  ruleType: string;
  tableKey: string;
  attributeKey: string;
}) => postApi<DecisionTable>(`${MAINTAIN}/add-condition-def`, payload);
export const maintainRemoveConditionDef = (payload: {
  ruleType: string;
  tableKey: string;
  conditionDefKey: string;
}) => postApi<DecisionTable>(`${MAINTAIN}/remove-condition-def`, payload);
export const maintainMoveConditionDef = (payload: {
  ruleType: string;
  tableKey: string;
  conditionDefKey: string;
  up: boolean;
}) => postApi<DecisionTable>(`${MAINTAIN}/move-condition-def`, payload);
export const maintainAddRow = (ruleType: string, tableKey: string) =>
  postApi<DecisionTable>(`${MAINTAIN}/add-row`, { ruleType, tableKey });
export const maintainEditRow = (payload: {
  ruleType: string;
  tableKey: string;
  rowKey: string;
  operatorKeys: string[];
  conditionValues: string[];
  resultValues: string[];
}) => postApi<DecisionTable>(`${MAINTAIN}/edit-row`, payload);
export const maintainRemoveRow = (
  ruleType: string,
  tableKey: string,
  rowKey: string,
) => postApi<DecisionTable>(`${MAINTAIN}/remove-row`, { ruleType, tableKey, rowKey });
export const maintainRecoverRow = (
  ruleType: string,
  tableKey: string,
  rowKey: string,
) => postApi<DecisionTable>(`${MAINTAIN}/recover-row`, { ruleType, tableKey, rowKey });
export const maintainCopyRow = (
  ruleType: string,
  tableKey: string,
  rowKey: string,
) => postApi<DecisionTable>(`${MAINTAIN}/copy-row`, { ruleType, tableKey, rowKey });
export const maintainMoveRow = (
  ruleType: string,
  tableKey: string,
  rowKey: string,
  up: boolean,
) => postApi<DecisionTable>(`${MAINTAIN}/move-row`, { ruleType, tableKey, rowKey, up });
export const maintainMoveRowTo = (
  ruleType: string,
  tableKey: string,
  rowKey: string,
  targetSeq: number,
) =>
  postApi<DecisionTable>(`${MAINTAIN}/move-row-to`, {
    ruleType,
    tableKey,
    rowKey,
    targetSeq,
  });
export const maintainHistory = (ruleType: string) =>
  getApi<RuleSetHistoryItem[]>(`${MAINTAIN}/history`, { params: { ruleType } });
export const maintainScript = (ruleType: string) =>
  getApi<RuleScript>(`${MAINTAIN}/script`, { params: { ruleType } });
export const maintainDeployApply = (payload: {
  ruleType: string;
  deployMethod: string;
  deployDate?: string;
}) => postApi<RuleSetDetail>(`${MAINTAIN}/deploy-apply`, payload);
export const maintainCancelDeployApply = (ruleType: string) =>
  postApi<RuleSetDetail>(`${MAINTAIN}/cancel-deploy-apply`, { ruleType });
export const maintainAttributes = (ruleType: string) =>
  getApi<RuleAttribute[]>(`${MAINTAIN}/attributes`, { params: { ruleType } });
export const maintainOperators = (paramType?: string) =>
  getApi<OperatorOption[]>(`${MAINTAIN}/operators`, {
    params: paramType ? { paramType } : undefined,
  });
export const maintainEnumOptions = (enumKey: string) =>
  getApi<EnumOption[]>(`${MAINTAIN}/enum-options`, { params: { enumKey } });

/** 规则审批 */
export const approveList = () => getApi<RuleSetTypeListItem[]>(`${APPROVE}/list`);
export const approveDetail = (ruleType: string) =>
  getApi<RuleSetDetail>(`${APPROVE}/detail`, { params: { ruleType } });
export const approveTable = (ruleType: string, tableKey: string) =>
  getApi<DecisionTable>(`${APPROVE}/table`, { params: { ruleType, tableKey } });
export const approveScript = (ruleType: string) =>
  getApi<RuleScript>(`${APPROVE}/script`, { params: { ruleType } });
export const approvePass = (ruleType: string) =>
  postApi<void>(`${APPROVE}/approve`, { ruleType });
export const approveReject = (ruleType: string) =>
  postApi<void>(`${APPROVE}/reject`, { ruleType });
