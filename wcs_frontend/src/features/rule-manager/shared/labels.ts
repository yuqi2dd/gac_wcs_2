import type { CSSProperties } from 'react';

/** 对齐 workbench_strings_zh.properties 的规则状态文案。 */
const RULE_STATUS_LABELS: Record<string, string> = {
  'rule.unmodified': '未修改',
  'rule.modified': '已修改',
  'rule.appliedDeployment': '部署待审批',
  'rule.toDeploy': '待部署',
  'rule.appliedCancelDeployment': '撤销部署待审批',
  'rule.added': '新增',
  'rule.deleted': '已删除',
  'rule.reject': '审批拒绝',
};

const DEPLOY_METHOD_LABELS: Record<string, string> = {
  '0': '不指定时间',
  '1': '指定时间',
};

export const formatRuleStatus = (status?: string | null) => {
  if (!status) return '';
  return RULE_STATUS_LABELS[status] || status;
};

export const formatDeployMethod = (method?: string | null) => {
  if (method == null || method === '') return '';
  return DEPLOY_METHOD_LABELS[method] || method;
};

/** 兼容旧 REUI HTML 实体运算符。 */
export const formatOperatorDisplay = (text?: string | null) => {
  if (text == null || text === '') return '';
  return text
    .replace(/&gt;/g, '>')
    .replace(/&lt;/g, '<')
    .replace(/&amp;/g, '&')
    .replace(/&quot;/g, '"');
};

export const formatModifyInfo = (user?: string, time?: string) => {
  const u = user || '';
  const t = time || '';
  if (!u && !t) return '';
  return `${u} / ${t}`;
};

/** 决策表行变更状态（create/modify/delete/newAndUpdate）。 */
export type RowChangeStatusMeta = {
  label: string;
  /** antd Tag color */
  tagColor: string;
  /** 行左侧色条 */
  accentColor: string;
  /** 删除态：弱化 + 删除线 */
  deleted?: boolean;
};

/** 图例顺序。 */
export const ROW_CHANGE_STATUS_LEGEND = [
  'create',
  'modify',
  'delete',
  'newAndUpdate',
] as const;

export const getRowChangeStatusMeta = (
  statusCode?: string | null,
): RowChangeStatusMeta | undefined => {
  switch (statusCode) {
    case 'create':
      return { label: '新增', tagColor: 'success', accentColor: '#52c41a' };
    case 'modify':
      return { label: '修改', tagColor: 'warning', accentColor: '#fa8c16' };
    case 'delete':
      return {
        label: '删除',
        tagColor: 'default',
        accentColor: '#8c8c8c',
        deleted: true,
      };
    case 'newAndUpdate':
      return { label: '新增并修改', tagColor: 'purple', accentColor: '#722ed1' };
    default:
      return undefined;
  }
};

export const formatRowChangeStatus = (statusCode?: string | null) =>
  getRowChangeStatusMeta(statusCode)?.label || '';

/** 行样式：左侧色条；删除行弱化。 */
export const getRowChangeStatusRowStyle = (
  statusCode?: string | null,
): CSSProperties | undefined => {
  const meta = getRowChangeStatusMeta(statusCode);
  if (!meta) return undefined;
  return {
    boxShadow: `inset 3px 0 0 ${meta.accentColor}`,
    ...(meta.deleted
      ? { opacity: 0.65, textDecoration: 'line-through' as const }
      : {}),
  };
};
