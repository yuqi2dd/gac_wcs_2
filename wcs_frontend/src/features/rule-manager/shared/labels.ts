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

/** 决策表行底色：对齐旧 editTable.jsp / ruleeditcolors。 */
export const rowStatusBackground = (statusCode?: string | null) => {
  switch (statusCode) {
    case 'create':
      return '#a0ca4e'; // 绿色：新增
    case 'modify':
      return 'red'; // 红色：修改
    case 'delete':
      return 'lightgrey'; // 灰色：删除
    case 'newAndUpdate':
      return 'yellow'; // 黄色：新增并修改
    default:
      return undefined;
  }
};
