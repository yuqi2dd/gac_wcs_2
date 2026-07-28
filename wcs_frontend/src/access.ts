import type { WcsCurrentUser } from '@/services/auth';

export default function access(
  initialState:
    | { currentUser?: WcsCurrentUser; permissions?: string[] }
    | undefined,
) {
  const { currentUser, permissions: statePermissions } = initialState ?? {};
  const roles = currentUser?.roles ?? [];
  const permissions = statePermissions ?? currentUser?.permissions ?? [];

  return {
    canAdmin: roles.includes('admin'),
    canViewTaskQuery: permissions.includes('collection-query.task-query.view'),
    canViewContractQuery: permissions.includes(
      'collection-query.contract-query.view',
    ),
    canViewCaseQuery: permissions.includes('collection-query.case-query.view'),
    canHandleCaseEntrustSetting: permissions.includes(
      'case-manager.case-entrust-setting.execute',
    ),
    canHandleCollectionTasks: permissions.includes(
      'case-manager.collection-tasks.execute',
    ),
    canHandleAgentOutsourceCases: permissions.includes(
      'case-manager.agent-outsource-cases.execute',
    ),
    canHandleTaskReminder: permissions.includes(
      'case-manager.task-reminder.execute',
    ),
    // 消息为登录后基础能力：无菜单权限也可进入查看；维护按钮另受 canHandleMessageManage 控制
    canViewMessageManage: Boolean(currentUser),
    canViewMessageNotice:
      Boolean(currentUser) ||
      permissions.includes('message-notice.notice-manage.execute'),
    canHandleMessageManage: permissions.includes(
      'message-notice.message-manage.execute',
    ),
    canHandleNoticeManage: permissions.includes(
      'message-notice.notice-manage.execute',
    ),
    canViewRuleQuery: permissions.includes('rule-manager.rule-query.view'),
    canViewRuleMaintain: permissions.includes(
      'rule-manager.rule-maintain.execute',
    ),
    canViewRuleApprove: permissions.includes(
      'rule-manager.rule-approve.execute',
    ),
    canViewSmsRule: permissions.includes('rule-manager.sms-rule.execute'),
    canViewLetterRule: permissions.includes(
      'rule-manager.letter-rule.execute',
    ),
    canViewRuleManager:
      permissions.includes('rule-manager.rule-query.view') ||
      permissions.includes('rule-manager.rule-maintain.execute') ||
      permissions.includes('rule-manager.rule-approve.execute') ||
      permissions.includes('rule-manager.sms-rule.execute') ||
      permissions.includes('rule-manager.letter-rule.execute'),
    canViewParallelRecords: permissions.includes(
      'case-manager.parallel-records.view',
    ),
    canCreateMandatoryColl: permissions.includes(
      'case-manager.mandatory-coll.create.execute',
    ),
    canViewMandatoryCollManage:
      permissions.includes('case-manager.mandatory-coll.manage.view') ||
      permissions.includes('case-manager.mandatory-coll.manage.execute'),
    canManageMandatoryColl: permissions.includes(
      'case-manager.mandatory-coll.manage.execute',
    ),
    canReassignTasks: permissions.includes(
      'case-manager.task-reassign.execute',
    ),
    canViewSensitiveInfoApproval:
      permissions.includes('case-manager.sensitive-info-approval.view') ||
      permissions.includes('case-manager.sensitive-info-approval.manage'),
    canManageSensitiveInfoApproval: permissions.includes(
      'case-manager.sensitive-info-approval.manage',
    ),
    canViewUsers: permissions.includes('system.user.view'),
    canManageUsers: permissions.includes('system.user.manage'),
    canViewPositions: permissions.includes('system.position.view'),
    canManagePositions: permissions.includes('system.position.manage'),
    canViewRoles: permissions.includes('system.role.view'),
    canManageRoles: permissions.includes('system.role.manage'),
    canViewModelTypes: permissions.includes('system-admin.model-type.view'),
    canManageModelTypes: permissions.includes('system-admin.model-type.manage'),
    canViewModels: permissions.includes('system-admin.model.view'),
    canManageModels: permissions.includes('system-admin.model.manage'),
    canViewSystemParams: permissions.includes('system-admin.system-param.view'),
    canManageSystemParams: permissions.includes(
      'system-admin.system-param.manage',
    ),
    canViewPortfolioRates: permissions.includes(
      'biz-parameters.portfolio-rate.view',
    ),
    canManagePortfolioRates: permissions.includes(
      'biz-parameters.portfolio-rate.manage',
    ),
    canViewAgentRates: permissions.includes('biz-parameters.agent-rate.view'),
    canManageAgentRates: permissions.includes(
      'biz-parameters.agent-rate.manage',
    ),
    canViewPrepaymentChargeRules: permissions.includes(
      'biz-parameters.prepayment-charge-percentage-rule.view',
    ),
    canManagePrepaymentChargeRules: permissions.includes(
      'biz-parameters.prepayment-charge-percentage-rule.manage',
    ),
    canViewCsUserAreas: permissions.includes(
      'biz-parameters.cs-user-area.view',
    ),
    canManageCsUserAreas: permissions.includes(
      'biz-parameters.cs-user-area.manage',
    ),
    canViewCaseTypes: permissions.includes('biz-parameters.case-type.view'),
    canManageCaseTypes: permissions.includes('biz-parameters.case-type.manage'),
    canViewCollectionCodes: permissions.includes(
      'biz-parameters.collection-code.view',
    ),
    canManageCollectionCodes: permissions.includes(
      'biz-parameters.collection-code.manage',
    ),
    canViewOutboundPhones: permissions.includes(
      'biz-parameters.outbound-phone.view',
    ),
    canManageOutboundPhones: permissions.includes(
      'biz-parameters.outbound-phone.manage',
    ),
    canViewAccountEventCodes: permissions.includes(
      'biz-parameters.account-event-code.view',
    ),
    canManageAccountEventCodes: permissions.includes(
      'biz-parameters.account-event-code.manage',
    ),
    canViewUserAgents: permissions.includes('biz-parameters.user-agent.view'),
    canManageUserAgents: permissions.includes(
      'biz-parameters.user-agent.manage',
    ),
    canViewSystemEntityManage: permissions.includes(
      'biz-parameters.system-entity-manage.view',
    ),
    canManageSystemEntityManage: permissions.includes(
      'biz-parameters.system-entity-manage.manage',
    ),
    canViewTaskCategories: permissions.includes(
      'biz-parameters.task-category.view',
    ),
    canManageTaskCategories: permissions.includes(
      'biz-parameters.task-category.manage',
    ),
    canViewChannelTemplateAuth: permissions.includes(
      'template-management.channel-template-auth.view',
    ),
    canManageChannelTemplateAuth: permissions.includes(
      'template-management.channel-template-auth.manage',
    ),
    canViewSmsTemplates: permissions.includes(
      'template-management.sms-template.view',
    ),
    canManageSmsTemplates: permissions.includes(
      'template-management.sms-template.manage',
    ),
    canViewScriptManagement: permissions.includes(
      'template-management.script-management.view',
    ),
    canManageScriptManagement: permissions.includes(
      'template-management.script-management.manage',
    ),
    canViewBizParameters:
      permissions.includes('biz-parameters.portfolio-rate.view') ||
      permissions.includes('biz-parameters.agent-rate.view') ||
      permissions.includes('biz-parameters.prepayment-charge-percentage-rule.view') ||
      permissions.includes('biz-parameters.cs-user-area.view') ||
      permissions.includes('biz-parameters.case-type.view') ||
      permissions.includes('biz-parameters.collection-code.view') ||
      permissions.includes('biz-parameters.outbound-phone.view') ||
      permissions.includes('biz-parameters.account-event-code.view') ||
      permissions.includes('biz-parameters.user-agent.view') ||
      permissions.includes('biz-parameters.system-entity-manage.view') ||
      permissions.includes('biz-parameters.task-category.view') ||
      permissions.includes('biz-parameters.operation-link.view') ||
      permissions.includes('biz-parameters.tab-page-link.view'),
    canViewTemplateManagement: permissions.includes(
      'template-management.channel-template-auth.view',
    ) ||
      permissions.includes('template-management.sms-template.view') ||
      permissions.includes('template-management.script-management.view'),
    canViewOperationLinks: permissions.includes(
      'biz-parameters.operation-link.view',
    ),
    canManageOperationLinks: permissions.includes(
      'biz-parameters.operation-link.manage',
    ),
    canViewTabPageLinks: permissions.includes(
      'biz-parameters.tab-page-link.view',
    ),
    canManageTabPageLinks: permissions.includes(
      'biz-parameters.tab-page-link.manage',
    ),
    canViewCategoryPositions: permissions.includes(
      'system.category-position.view',
    ),
    canManageCategoryPositions: permissions.includes(
      'system.category-position.manage',
    ),
    canViewFieldCities: permissions.includes('system.field-city.view'),
    canManageFieldCities: permissions.includes('system.field-city.manage'),
    canViewControllerCities: permissions.includes('system.controller-city.view'),
    canManageControllerCities: permissions.includes(
      'system.controller-city.manage',
    ),
    canViewTerminalUsers: permissions.includes(
      'system-admin.terminal-user.view',
    ),
    canManageTerminalUsers: permissions.includes(
      'system-admin.terminal-user.manage',
    ),
    canViewSensitiveOperations: permissions.includes(
      'system-admin.sensitive-operation.view',
    ),
    canViewLogonHis: permissions.includes('system.logon-his.view'),
    canViewSmsRecord: permissions.includes('system.sms-record.view'),
    canViewMaintainHistory: permissions.includes(
      'system-admin.maintain-history.view',
    ),
    canViewSystem:
      permissions.includes('system.user.view') ||
      permissions.includes('system.position.view') ||
      permissions.includes('system.role.view') ||
      permissions.includes('system.category-position.view') ||
      permissions.includes('system.field-city.view') ||
      permissions.includes('system.controller-city.view') ||
      permissions.includes('system.logon-his.view') ||
      permissions.includes('system.sms-record.view'),
    canViewSystemAdmin:
      permissions.includes('system.user.view') ||
      permissions.includes('system.position.view') ||
      permissions.includes('system.role.view') ||
      permissions.includes('system-admin.model-type.view') ||
      permissions.includes('system-admin.model.view') ||
      permissions.includes('system-admin.system-param.view') ||
      permissions.includes('system-admin.maintain-history.view') ||
      permissions.includes('system-admin.terminal-user.view') ||
      permissions.includes('system-admin.sensitive-operation.view'),
  };
}
