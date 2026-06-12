import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '决策表详情',
    data: { key: 'rule-table' },
    loadComponent: () => import('./rule-table-view.component').then(c => c.RuleTableComponent)
  }
] satisfies Route[];
