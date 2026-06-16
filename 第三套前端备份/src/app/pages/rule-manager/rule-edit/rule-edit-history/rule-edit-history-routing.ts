import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '编辑历史',
    data: { key: 'rule-edit-history' },
    loadComponent: () => import('./rule-edit-history.component').then(c => c.RuleEditHistoryComponent)
  }
] satisfies Route[];
