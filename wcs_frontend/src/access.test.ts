import { describe, expect, it } from 'vitest';
import access from './access';

describe('access', () => {
  it('should expose new business and system permissions', () => {
    const result = access({
      currentUser: {
        id: 'u-admin',
        username: 'admin',
        name: '管理员',
        roles: ['admin'],
        permissions: [
          'case-manager.case-entrust-setting.execute',
          'case-manager.agent-outsource-cases.execute',
          'case-manager.task-reminder.execute',
          'case-manager.parallel-records.view',
          'case-manager.mandatory-coll.create.execute',
          'case-manager.mandatory-coll.manage.view',
          'case-manager.mandatory-coll.manage.execute',
          'case-manager.sensitive-info-approval.view',
          'case-manager.sensitive-info-approval.manage',
          'collection-query.task-query.view',
          'collection-query.contract-query.view',
          'collection-query.case-query.view',
          'collection-query.litigation-query.view',
          'biz-parameters.portfolio-rate.view',
          'biz-parameters.portfolio-rate.manage',
          'biz-parameters.agent-rate.view',
          'biz-parameters.agent-rate.manage',
          'biz-parameters.prepayment-charge-percentage-rule.view',
          'biz-parameters.prepayment-charge-percentage-rule.manage',
          'biz-parameters.cs-user-area.view',
          'biz-parameters.cs-user-area.manage',
          'biz-parameters.collection-code.view',
          'biz-parameters.collection-code.manage',
          'biz-parameters.outbound-phone.view',
          'biz-parameters.outbound-phone.manage',
          'biz-parameters.account-event-code.view',
          'biz-parameters.account-event-code.manage',
          'biz-parameters.user-agent.view',
          'biz-parameters.user-agent.manage',
          'biz-parameters.system-entity-manage.view',
          'biz-parameters.system-entity-manage.manage',
          'system.field-city.view',
          'system.field-city.manage',
          'system.controller-city.view',
          'system.controller-city.manage',
        ],
      },
    });

    expect(result.canAdmin).toBe(true);
    expect(result.canHandleCaseEntrustSetting).toBe(true);
    expect(result.canHandleAgentOutsourceCases).toBe(true);
    expect(result.canHandleTaskReminder).toBe(true);
    expect(result.canViewParallelRecords).toBe(true);
    expect(result.canCreateMandatoryColl).toBe(true);
    expect(result.canViewMandatoryCollManage).toBe(true);
    expect(result.canManageMandatoryColl).toBe(true);
    expect(result.canViewSensitiveInfoApproval).toBe(true);
    expect(result.canManageSensitiveInfoApproval).toBe(true);
    expect(result.canViewTaskQuery).toBe(true);
    expect(result.canViewContractQuery).toBe(true);
    expect(result.canViewCaseQuery).toBe(true);
    expect(result.canViewLitigationQuery).toBe(true);
    expect(result.canViewPortfolioRates).toBe(true);
    expect(result.canManagePortfolioRates).toBe(true);
    expect(result.canViewAgentRates).toBe(true);
    expect(result.canManageAgentRates).toBe(true);
    expect(result.canViewPrepaymentChargeRules).toBe(true);
    expect(result.canManagePrepaymentChargeRules).toBe(true);
    expect(result.canViewCsUserAreas).toBe(true);
    expect(result.canManageCsUserAreas).toBe(true);
    expect(result.canViewCollectionCodes).toBe(true);
    expect(result.canManageCollectionCodes).toBe(true);
    expect(result.canViewOutboundPhones).toBe(true);
    expect(result.canManageOutboundPhones).toBe(true);
    expect(result.canViewAccountEventCodes).toBe(true);
    expect(result.canManageAccountEventCodes).toBe(true);
    expect(result.canViewUserAgents).toBe(true);
    expect(result.canManageUserAgents).toBe(true);
    expect(result.canViewSystemEntityManage).toBe(true);
    expect(result.canManageSystemEntityManage).toBe(true);
    expect(result.canViewFieldCities).toBe(true);
    expect(result.canManageFieldCities).toBe(true);
    expect(result.canViewControllerCities).toBe(true);
    expect(result.canManageControllerCities).toBe(true);
    expect(result.canViewBizParameters).toBe(true);
    expect(result.canViewSystem).toBe(true);
  });

  it('should return canAdmin false when currentUser is undefined', () => {
    const initialState = {
      currentUser: undefined,
    };

    const result = access(initialState);

    expect(result.canAdmin).toBeFalsy();
  });

  it('should return canAdmin false when initialState is undefined', () => {
    const result = access(undefined);

    expect(result.canAdmin).toBeFalsy();
  });

  it('should allow sensitive info approval menu visibility with manage permission only', () => {
    const result = access({
      permissions: ['case-manager.sensitive-info-approval.manage'],
    });

    expect(result.canViewSensitiveInfoApproval).toBe(true);
    expect(result.canManageSensitiveInfoApproval).toBe(true);
  });
});
