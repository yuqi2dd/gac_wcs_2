import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '规则集编辑详情',
    data: { key: 'rule-edit-detail' },
    loadComponent: () => import('./rule-edit-detail.component').then(c => c.RuleEditDetailComponent)
  }
] satisfies Route[];
