import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '规则编辑列表',
    data: { key: 'rule-edit' },
    loadComponent: () => import('./rule-edit.component').then(c => c.RuleEditComponent)
  },
  {
    path: 'table',
    title: '编辑决策表',
    data: { key: 'rule-edit-table' },
    loadComponent: () => import('./rule-edit-table/rule-edit-table.component').then(c => c.RuleEditTableComponent)
  }
] satisfies Route[];
