/**
 * 菜单 URL → 权限码表驱动映射。
 * derivePermissions 只做匹配，新增菜单在此追加规则即可。
 *
 * 中期目标：后端 /home 直接下发 permission codes，前端不再猜 URL。
 */

export type MenuPermissionRule = {
  /** 规范化后的新系统路径（带前导 /） */
  paths: string[];
  /** 旧 JSP URL 子串匹配（并行期兼容） */
  legacyMatchers?: string[];
  /** 授予的权限码 */
  permissions: string[];
};

export const MENU_PERMISSION_RULES: MenuPermissionRule[] = [
  {
    paths: ['/collection-query/task-query'],
    legacyMatchers: ['base/taskquery/taskquery.jsp'],
    permissions: ['collection-query.task-query.view'],
  },
  {
    paths: ['/collection-query/contract-query'],
    permissions: ['collection-query.contract-query.view'],
  },
  {
    paths: ['/collection-query/case-query'],
    permissions: ['collection-query.case-query.view'],
  },
  {
    paths: ['/collection-query/agent-case-query'],
    legacyMatchers: ['base/agentCaseQuery/agentCaseQuery.jsp'],
    permissions: ['collection-query.agent-case-query.view'],
  },
  {
    paths: ['/collection-query/litigation-query'],
    legacyMatchers: ['base/litigationquery/litigationquery.jsp'],
    permissions: ['collection-query.litigation-query.view'],
  },
  {
    paths: ['/case-manager/task-reassign'],
    permissions: ['case-manager.task-reassign.execute'],
  },
  {
    paths: ['/case-manager/case-entrust-setting'],
    permissions: ['case-manager.case-entrust-setting.execute'],
  },
  {
    paths: ['/case-manager/agent-outsource-cases'],
    permissions: ['case-manager.agent-outsource-cases.execute'],
  },
  {
    paths: [
      '/case-manager/collection-tasks',
      '/case-manager/case-entrust-handling',
    ],
    permissions: ['case-manager.collection-tasks.execute'],
  },
  {
    paths: ['/case-manager/task-reminder'],
    permissions: ['case-manager.task-reminder.execute'],
  },
  {
    paths: ['/message-notice/message-manage'],
    permissions: ['message-notice.message-manage.execute'],
  },
  {
    paths: ['/message-notice/notice-manage'],
    permissions: ['message-notice.notice-manage.execute'],
  },
  {
    paths: ['/rule-manager/rule-query'],
    permissions: ['rule-manager.rule-query.view'],
  },
  {
    paths: ['/rule-manager/rule-maintain'],
    permissions: ['rule-manager.rule-maintain.execute'],
  },
  {
    paths: ['/rule-manager/rule-approve'],
    permissions: ['rule-manager.rule-approve.execute'],
  },
  {
    paths: ['/rule-manager/sms-rule'],
    permissions: ['rule-manager.sms-rule.execute'],
  },
  {
    paths: ['/rule-manager/letter-rule'],
    permissions: ['rule-manager.letter-rule.execute'],
  },
  {
    paths: ['/case-manager/parallel-records'],
    permissions: ['case-manager.parallel-records.view'],
  },
  {
    paths: ['/case-manager/mandatory-coll/create'],
    permissions: ['case-manager.mandatory-coll.create.execute'],
  },
  {
    paths: ['/case-manager/mandatory-coll/manage'],
    permissions: [
      'case-manager.mandatory-coll.manage.view',
      'case-manager.mandatory-coll.manage.execute',
    ],
  },
  {
    paths: ['/case-manager/sensitive-info-approval'],
    permissions: [
      'case-manager.sensitive-info-approval.view',
      'case-manager.sensitive-info-approval.manage',
    ],
  },
  {
    paths: ['/system/user'],
    permissions: ['system.user.view', 'system.user.manage'],
  },
  {
    paths: ['/system/position'],
    permissions: ['system.position.view', 'system.position.manage'],
  },
  {
    paths: ['/system/role-manager'],
    permissions: ['system.role.view', 'system.role.manage'],
  },
  {
    paths: ['/system/category-position'],
    permissions: [
      'system.category-position.view',
      'system.category-position.manage',
    ],
  },
  {
    paths: ['/system-admin/model-type'],
    permissions: [
      'system-admin.model-type.view',
      'system-admin.model-type.manage',
    ],
  },
  {
    paths: ['/system-admin/model'],
    permissions: ['system-admin.model.view', 'system-admin.model.manage'],
  },
  {
    paths: ['/system-admin/system-param'],
    permissions: [
      'system-admin.system-param.view',
      'system-admin.system-param.manage',
    ],
  },
  {
    paths: ['/biz-parameters/portfolio-rate'],
    permissions: [
      'biz-parameters.portfolio-rate.view',
      'biz-parameters.portfolio-rate.manage',
    ],
  },
  {
    paths: ['/biz-parameters/agent-rate'],
    permissions: [
      'biz-parameters.agent-rate.view',
      'biz-parameters.agent-rate.manage',
    ],
  },
  {
    paths: ['/biz-parameters/prepayment-charge-percentage-rule'],
    permissions: [
      'biz-parameters.prepayment-charge-percentage-rule.view',
      'biz-parameters.prepayment-charge-percentage-rule.manage',
    ],
  },
  {
    paths: ['/biz-parameters/cs-user-area'],
    permissions: [
      'biz-parameters.cs-user-area.view',
      'biz-parameters.cs-user-area.manage',
    ],
  },
  {
    paths: ['/biz-parameters/case-type'],
    permissions: [
      'biz-parameters.case-type.view',
      'biz-parameters.case-type.manage',
    ],
  },
  {
    paths: ['/biz-parameters/dealer'],
    permissions: [
      'biz-parameters.dealer.view',
      'biz-parameters.dealer.manage',
    ],
  },
  {
    paths: ['/biz-parameters/collection-code'],
    permissions: [
      'biz-parameters.collection-code.view',
      'biz-parameters.collection-code.manage',
    ],
  },
  {
    paths: ['/biz-parameters/outbound-phone'],
    permissions: [
      'biz-parameters.outbound-phone.view',
      'biz-parameters.outbound-phone.manage',
    ],
  },
  {
    paths: ['/biz-parameters/account-event-code'],
    permissions: [
      'biz-parameters.account-event-code.view',
      'biz-parameters.account-event-code.manage',
    ],
  },
  {
    paths: ['/biz-parameters/user-agent'],
    permissions: [
      'biz-parameters.user-agent.view',
      'biz-parameters.user-agent.manage',
    ],
  },
  {
    paths: ['/biz-parameters/system-entity-manage'],
    permissions: [
      'biz-parameters.system-entity-manage.view',
      'biz-parameters.system-entity-manage.manage',
    ],
  },
  {
    paths: ['/biz-parameters/collection-que-define'],
    permissions: [
      'biz-parameters.task-category.view',
      'biz-parameters.task-category.manage',
    ],
  },
  {
    paths: ['/biz-parameters/operation-link'],
    permissions: [
      'biz-parameters.operation-link.view',
      'biz-parameters.operation-link.manage',
    ],
  },
  {
    paths: ['/biz-parameters/tab-page-link'],
    permissions: [
      'biz-parameters.tab-page-link.view',
      'biz-parameters.tab-page-link.manage',
    ],
  },
  {
    paths: ['/template-management/channel-template-auth'],
    permissions: [
      'template-management.channel-template-auth.view',
      'template-management.channel-template-auth.manage',
    ],
  },
  {
    paths: ['/template-management/sms-template'],
    permissions: [
      'template-management.sms-template.view',
      'template-management.sms-template.manage',
    ],
  },
  {
    paths: ['/template-management/script-management'],
    permissions: [
      'template-management.script-management.view',
      'template-management.script-management.manage',
    ],
  },
  {
    paths: ['/system-admin/maintain-history'],
    permissions: ['system-admin.maintain-history.view'],
  },
  {
    paths: ['/system-admin/terminal-user'],
    permissions: [
      'system-admin.terminal-user.view',
      'system-admin.terminal-user.manage',
    ],
  },
  {
    paths: ['/system-admin/sensitive-operation'],
    permissions: ['system-admin.sensitive-operation.view'],
  },
  {
    paths: ['/system/logon-his'],
    permissions: ['system.logon-his.view'],
  },
  {
    paths: ['/system/sms-record'],
    permissions: ['system.sms-record.view'],
  },
  {
    paths: ['/system/field-city'],
    permissions: ['system.field-city.view', 'system.field-city.manage'],
  },
  {
    paths: ['/system/controller-city'],
    permissions: [
      'system.controller-city.view',
      'system.controller-city.manage',
    ],
  },
  {
    paths: ['/outsource/assign-batch'],
    permissions: [
      'outsource.assign-batch.view',
      'outsource.assign-batch.manage',
    ],
  },
  {
    paths: ['/outsource/case-defer'],
    permissions: ['outsource.case-defer.view', 'outsource.case-defer.manage'],
  },
  {
    paths: ['/outsource/case-quit'],
    permissions: ['outsource.case-quit.view', 'outsource.case-quit.manage'],
  },
  {
    paths: ['/outsource/case-transmit'],
    permissions: [
      'outsource.case-transmit.view',
      'outsource.case-transmit.manage',
    ],
  },
  {
    paths: ['/outsource/amount-type-modify'],
    permissions: [
      'outsource.amount-type-modify.view',
      'outsource.amount-type-modify.manage',
    ],
  },
  {
    paths: ['/outsource/collection-action-import'],
    permissions: [
      'outsource.collection-action-import.view',
      'outsource.collection-action-import.manage',
    ],
  },
  {
    paths: ['/outsource/case-export'],
    permissions: [
      'outsource.case-export.view',
      'outsource.case-export.manage',
    ],
  },
  {
    paths: ['/outsource/agent-info'],
    permissions: ['outsource.agent-info.view', 'outsource.agent-info.manage'],
  },
  {
    paths: ['/outsource/agent-commission-info'],
    permissions: [
      'outsource.agent-commission-info.view',
      'outsource.agent-commission-info.manage',
    ],
  },
  {
    paths: ['/outsource/commission-invoice'],
    permissions: [
      'outsource.commission-invoice.view',
      'outsource.commission-invoice.manage',
    ],
  },
  {
    paths: ['/outsource/commission-rate'],
    permissions: [
      'outsource.commission-rate.view',
      'outsource.commission-rate.manage',
    ],
  },
  {
    paths: ['/outsource/auto-assign-rules'],
    permissions: [
      'outsource.auto-assign-rules.view',
      'outsource.auto-assign-rules.manage',
    ],
  },
  {
    paths: ['/outsource/auto-assign-logs'],
    permissions: [
      'outsource.auto-assign-logs.view',
      'outsource.auto-assign-logs.manage',
    ],
  },
];
