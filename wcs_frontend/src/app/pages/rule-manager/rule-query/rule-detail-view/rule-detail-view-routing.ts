import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '规则集详情',
    data: { key: 'rule-detail' },
    loadComponent: () => import('./rule-detail-view.component').then(c => c.RuleDetailComponent)
  }
] satisfies Route[];
