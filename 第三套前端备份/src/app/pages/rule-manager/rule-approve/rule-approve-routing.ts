import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '规则审批',
    data: { key: 'rule-approve' },
    loadComponent: () => import('./rule-approve.component').then(c => c.RuleApproveComponent)
  }
] satisfies Route[];
