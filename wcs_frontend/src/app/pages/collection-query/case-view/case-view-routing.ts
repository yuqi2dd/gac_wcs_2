import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '案件详情',
    data: { key: 'case-view' },
    loadComponent: () => import('./case-view.component').then(m => m.CaseViewComponent)
  }
] satisfies Route[];
