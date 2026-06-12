import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: 'ruleApproveDetail.title',
    data: { key: 'rule-approve-detail' },
    loadComponent: () => import('./rule-approve-detail.component').then(c => c.RuleApproveDetailComponent)
  }
] satisfies Route[];
