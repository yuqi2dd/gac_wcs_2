import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '定义条件列表',
    data: { key: 'rule-edit-condition' },
    loadComponent: () => import('./rule-edit-condition.component').then(c => c.ConditionListComponent)
  }
] satisfies Route[];
