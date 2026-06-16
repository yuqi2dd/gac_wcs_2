import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '信函规则表',
    data: { key: 'letter-rule', tableId: 'TAB_002', titleI18nKey: '信函规则表' },
    loadComponent: () => import('../sms-rule/sms-rule.component').then(c => c.SmsRuleComponent)
  },
  {
    path: 'condition',
    title: '信函规则条件',
    data: { key: 'letter-rule-condition', tableId: 'TAB_002', titleI18nKey: '信函规则条件' },
    loadComponent: () => import('../sms-rule/sms-rule-condition/sms-rule-condition.component').then(c => c.SmsRuleConditionComponent)
  }
] satisfies Route[];
