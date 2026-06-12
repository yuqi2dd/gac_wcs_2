import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '推送规则表',
    data: { key: 'push-rule', tableId: 'TAB_003', titleI18nKey: '推送规则表' },
    loadComponent: () => import('../sms-rule/sms-rule.component').then(c => c.SmsRuleComponent)
  },
  {
    path: 'condition',
    title: '推送规则条件',
    data: { key: 'push-rule-condition', tableId: 'TAB_003', titleI18nKey: '推送规则条件' },
    loadComponent: () => import('../sms-rule/sms-rule-condition/sms-rule-condition.component').then(c => c.SmsRuleConditionComponent)
  }
] satisfies Route[];
