import { Route } from '@angular/router';

import { DefaultComponent } from './default.component';

export default [
  {
    path: '',
    component: DefaultComponent,
    data: { shouldDetach: 'no', preload: true },
    canActivateChild: [],
    children: [
      { path: '', redirectTo: 'databoard', pathMatch: 'full' },
      {
        path: 'databoard',
        loadChildren: () => import('../../pages/home/home-routing')
      },
      {
        path: 'home',
        redirectTo: 'databoard',
        pathMatch: 'full'
      },
      {
        path: 'collection-query',
        loadChildren: () => import('../../pages/collection-query/collection-query-routing')
      },
      {
        path: 'collection-monitor',
        loadChildren: () => import('../../pages/collection-monitor/collection-monitor-routing')
      },
      {
        path: 'reports',
        loadChildren: () => import('../../pages/reports/reports-routing')
      },
      {
        path: 'message',
        loadChildren: () => import('../../pages/message/message-routing')
      },
      {
        path: 'system',
        loadChildren: () => import('../../pages/system/system-routing')
      },
      {
        path: 'system-admin',
        loadChildren: () => import('../../pages/system-admin/system-admin-routing')
      },
      {
        path: 'template',
        loadChildren: () => import('../../pages/template/template-routing')
      },
      {
        path: 'case-manager',
        loadChildren: () => import('../../pages/case-manager/case-manager-routing')
      },
      {
        path: 'rule-manager',
        loadChildren: () => import('../../pages/rule-manager/rule-manager-routing')
      },
      {
        path: 'biz-parameters',
        loadChildren: () => import('../../pages/biz-parameters/biz-parameters-routing')
      },
      {
        path: 'batch',
        loadChildren: () => import('../../pages/batch/batch-routing')
      },
      // 此路由用于tab刷新时占位组件
      {
        path: 'refresh-empty',
        title: 'refresh-empty',
        data: { key: 'refresh-empty', shouldDetach: 'no' },
        loadComponent: () => import('./refresh-empty/refresh-empty.component').then(m => m.RefreshEmptyComponent)
      }
    ]
  }
] satisfies Route[];
