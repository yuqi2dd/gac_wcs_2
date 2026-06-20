import { describe, expect, it } from 'vitest';
import { derivePermissions } from './legacy-api';

describe('derivePermissions', () => {
  it('should map legacy urls for system entity manage and field city pages', () => {
    const permissions = derivePermissions({
      collectionCode: {
        url: 'base/collectioncode/collectioncodelist.jsp?objectName=CollectionCode&objectEvent=Query',
      },
      caseEntrustSetting: {
        url: 'base/entrustment/entrustmentQuery.jsp?objectName=TaskEntrustment&objectEvent=PreQuery',
      },
      portfolioRate: {
        url: 'base/portfolioReview/portfolioRate.jsp?objectName=portfolio&objectEvent=UpdatePortfolioRate',
      },
      agentRate: {
        url: 'base/agentrate/agentratelist.jsp?objectName=AgentRate&objectEvent=Query',
      },
      etChargeRule: {
        url: 'base/etconfig/etconfiglist.jsp?objectName=EtConfig&objectEvent=Query',
      },
      csUserArea: {
        url: 'base/csuserarea/csarealist.jsp?objectName=CsUserArea&objectEvent=ListCsUser',
      },
      outboundPhone: {
        url: '/default/biz-parameters/outbound-phone',
      },
      taskReminder: {
        url: '/default/case-manager/task-reminder',
      },
      agentOutsourceCases: {
        url: 'collection/agent/cs/caselist.jsp?objectName=AgentCaseManager&objectEvent=Query',
      },
      parallelRecords: {
        url: 'base/task/parallelRecords.jsp?objectName=TaskManager&objectEvent=ParallelRecords',
      },
      mandatoryCreate: {
        url: 'base/mandatoryColl/contractquery.jsp?objectName=ContractQueryMC&objectEvent=View&queryType=McContract',
      },
      mandatoryManage: {
        url: 'base/mandatoryColl/mandatoryContractList.jsp?objectName=MandatoryCollMana&objectEvent=Query',
      },
      accountEventCode: {
        url: 'base/acoountEventCode/accEventCodelists.jsp?objectName=AccountEventCode&objectEvent=ViewList',
      },
      systemEntity: {
        url: 'base/systemcode/syatem_entity_manage.jsp',
      },
      fieldCity: {
        url: 'base/fieldcity/citylist.jsp?objectName=FieldCity&objectEvent=QueryCity',
      },
      controllerCity: {
        url: '/default/system/controller-city',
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
    expect(permissions).toContain('biz-parameters.system-entity-manage.view');
    expect(permissions).toContain('biz-parameters.system-entity-manage.manage');
    expect(permissions).toContain('case-manager.agent-outsource-cases.execute');
    expect(permissions).toContain('case-manager.case-entrust-setting.execute');
    expect(permissions).toContain('case-manager.task-reminder.execute');
    expect(permissions).toContain('case-manager.parallel-records.view');
    expect(permissions).toContain('case-manager.mandatory-coll.create.execute');
    expect(permissions).toContain('case-manager.mandatory-coll.manage.view');
    expect(permissions).toContain('case-manager.mandatory-coll.manage.execute');
    expect(permissions).toContain('system.field-city.view');
    expect(permissions).toContain('system.field-city.manage');
    expect(permissions).toContain('system.controller-city.view');
    expect(permissions).toContain('system.controller-city.manage');
  });

  it('should distinguish sms-template and script-management by legacy query string', () => {
    const smsPermissions = derivePermissions({
      smsTemplate: {
        url: 'base/templatemg/templatemglist.jsp?objectName=TemplateMG&objectEvent=Query&contentType=1003',
      },
    });
    const scriptPermissions = derivePermissions({
      scriptManagement: {
        url: 'base/templatemg/templatemglist.jsp?objectName=TemplateMG&objectEvent=Query&contentType=1004',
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
});
