import { Route } from '@angular/router';

export default [
  {
    path: 'task-query',
    loadChildren: () => import('./task-query/task-query-routing')
  },
  {
    path: 'account-query',
    loadChildren: () => import('./account-query/account-query-routing')
  },
  {
    path: 'case-query',
    loadChildren: () => import('./case-query/case-query-routing')
  },
  {
    path: 'case-view/:accountId/:caseId',
    loadChildren: () => import('./case-view/case-view-routing')
  }
] satisfies Route[];
