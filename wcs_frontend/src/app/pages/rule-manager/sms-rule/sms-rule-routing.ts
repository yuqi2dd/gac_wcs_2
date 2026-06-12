import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '短信规则表',
    data: { key: 'sms-rule', tableId: 'TAB_001' },
    loadComponent: () => import('./sms-rule.component').then(c => c.SmsRuleComponent)
  },
  {
    path: 'condition',
    title: '短信规则条件',
    data: { key: 'sms-rule-condition', tableId: 'TAB_001' },
    loadComponent: () => import('./sms-rule-condition/sms-rule-condition.component').then(c => c.SmsRuleConditionComponent)
  }
] satisfies Route[];
