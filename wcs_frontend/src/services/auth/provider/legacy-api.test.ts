import { describe, expect, it } from 'vitest';
import { derivePermissions } from './legacy-api';

describe('derivePermissions', () => {
  it('should map migrated collection case query menu url', () => {
    const permissions = derivePermissions({
      '20000060': {
        url: null,
        subMenus: [
          {
            id: '0100000004',
            url: '/collection-query/task-query',
            subMenus: [],
          },
          {
            id: '0000000820',
            url: '/collection-query/contract-query',
            subMenus: [],
          },
          {
            id: '0100000005',
            url: '/collection-query/case-query',
            subMenus: [],
          },
          {
            id: '3000000118',
            url: '/collection-query/litigation-query',
            subMenus: [],
          },
        ],
      },
    });

    expect(permissions).toContain('collection-query.task-query.view');
    expect(permissions).toContain('collection-query.contract-query.view');
    expect(permissions).toContain('collection-query.case-query.view');
    expect(permissions).toContain('collection-query.litigation-query.view');
  });

  it('should map legacy task query menu by model id and jsp url', () => {
    const permissions = derivePermissions({
      '20000060': {
        url: null,
        subMenus: [
          {
            id: '0100000004',
            url: 'base/taskquery/taskquery.jsp?objectName=TaskQuery&objectEvent=View&queryType=TeleTask',
            subMenus: [],
          },
        ],
      },
    });

    expect(permissions).toContain('collection-query.task-query.view');
  });

  it('should map legacy litigation query jsp url', () => {
    const permissions = derivePermissions({
      '20000060': {
        url: null,
        subMenus: [
          {
            id: '3000000118',
            url: 'base/litigationquery/litigationquery.jsp?objectName=LitigationQuery&objectEvent=View&queryType=LitigationCase',
            subMenus: [],
          },
        ],
      },
    });

    expect(permissions).toContain('collection-query.litigation-query.view');
  });

  it('should map migrated task query url without leading slash', () => {
    const permissions = derivePermissions({
      taskQuery: {
        url: 'collection-query/task-query',
      },
    });

    expect(permissions).toContain('collection-query.task-query.view');
  });

  it('should map SM_MODEL_NEW urls for migrated pages', () => {
    const permissions = derivePermissions({
      collectionCode: {
        url: '/biz-parameters/collection-code',
      },
      caseEntrustSetting: {
        url: '/case-manager/case-entrust-setting',
      },
      portfolioRate: {
        url: '/biz-parameters/portfolio-rate',
      },
      agentRate: {
        url: '/biz-parameters/agent-rate',
      },
      etChargeRule: {
        url: '/biz-parameters/prepayment-charge-percentage-rule',
      },
      csUserArea: {
        url: '/biz-parameters/cs-user-area',
      },
      outboundPhone: {
        url: '/biz-parameters/outbound-phone',
      },
      taskReminder: {
        url: '/case-manager/task-reminder',
      },
      messageManage: {
        url: '/message-notice/message-manage',
      },
      noticeManage: {
        url: '/message-notice/notice-manage',
      },
      agentOutsourceCases: {
        url: '/case-manager/agent-outsource-cases',
      },
      parallelRecords: {
        url: '/case-manager/parallel-records',
      },
      mandatoryCreate: {
        url: '/case-manager/mandatory-coll/create',
      },
      mandatoryManage: {
        url: '/case-manager/mandatory-coll/manage',
      },
      accountEventCode: {
        url: '/biz-parameters/account-event-code',
      },
      userAgent: {
        url: '/biz-parameters/user-agent',
      },
      systemEntity: {
        url: '/biz-parameters/system-entity-manage',
      },
      fieldCity: {
        url: '/system/field-city',
      },
      controllerCity: {
        url: '/system/controller-city',
      },
    });

    expect(permissions).toContain('biz-parameters.portfolio-rate.view');
    expect(permissions).toContain('biz-parameters.portfolio-rate.manage');
    expect(permissions).toContain('biz-parameters.agent-rate.view');
    expect(permissions).toContain('biz-parameters.agent-rate.manage');
    expect(permissions).toContain(
      'biz-parameters.prepayment-charge-percentage-rule.view',
    );
    expect(permissions).toContain(
      'biz-parameters.prepayment-charge-percentage-rule.manage',
    );
    expect(permissions).toContain('biz-parameters.cs-user-area.view');
    expect(permissions).toContain('biz-parameters.cs-user-area.manage');
    expect(permissions).toContain('biz-parameters.collection-code.view');
    expect(permissions).toContain('biz-parameters.collection-code.manage');
    expect(permissions).toContain('biz-parameters.outbound-phone.view');
    expect(permissions).toContain('biz-parameters.outbound-phone.manage');
    expect(permissions).toContain('biz-parameters.account-event-code.view');
    expect(permissions).toContain('biz-parameters.account-event-code.manage');
    expect(permissions).toContain('biz-parameters.user-agent.view');
    expect(permissions).toContain('biz-parameters.user-agent.manage');
    expect(permissions).toContain('biz-parameters.system-entity-manage.view');
    expect(permissions).toContain('biz-parameters.system-entity-manage.manage');
    expect(permissions).toContain('case-manager.agent-outsource-cases.execute');
    expect(permissions).toContain('case-manager.case-entrust-setting.execute');
    expect(permissions).toContain('case-manager.task-reminder.execute');
    expect(permissions).toContain('message-notice.message-manage.execute');
    expect(permissions).toContain('message-notice.notice-manage.execute');
    expect(permissions).toContain('case-manager.parallel-records.view');
    expect(permissions).toContain('case-manager.mandatory-coll.create.execute');
    expect(permissions).toContain('case-manager.mandatory-coll.manage.view');
    expect(permissions).toContain('case-manager.mandatory-coll.manage.execute');
    expect(permissions).toContain('system.field-city.view');
    expect(permissions).toContain('system.field-city.manage');
    expect(permissions).toContain('system.controller-city.view');
    expect(permissions).toContain('system.controller-city.manage');
  });

  it('should distinguish sms-template and script-management by migrated routes', () => {
    const smsPermissions = derivePermissions({
      smsTemplate: {
        url: '/template-management/sms-template',
      },
    });
    const scriptPermissions = derivePermissions({
      scriptManagement: {
        url: '/template-management/script-management',
      },
    });

    expect(smsPermissions).toContain('template-management.sms-template.view');
    expect(smsPermissions).not.toContain(
      'template-management.script-management.view',
    );
    expect(scriptPermissions).toContain(
      'template-management.script-management.view',
    );
    expect(scriptPermissions).not.toContain(
      'template-management.sms-template.view',
    );
  });

  it('should map sensitive info approval menu url to view and manage permissions', () => {
    const permissions = derivePermissions({
      '20000040': {
        url: null,
        subMenus: [
          {
            url: '/case-manager/sensitive-info-approval',
            subMenus: [],
          },
        ],
      },
    });

    expect(permissions).toContain('case-manager.sensitive-info-approval.view');
    expect(permissions).toContain('case-manager.sensitive-info-approval.manage');
  });
});
