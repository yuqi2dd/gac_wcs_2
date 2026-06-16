import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '编辑决策表',
    data: { key: 'rule-edit-table' },
    loadComponent: () => import('./rule-edit-table.component').then(c => c.RuleEditTableComponent)
  }
] satisfies Route[];
