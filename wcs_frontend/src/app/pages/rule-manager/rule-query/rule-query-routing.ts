import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '规则集查询',
    data: { key: 'rule-query' },
    loadComponent: () => import('./rule-query.component').then(c => c.RuleQueryComponent)
  }
] satisfies Route[];
