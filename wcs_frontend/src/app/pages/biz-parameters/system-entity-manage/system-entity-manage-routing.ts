import { Route } from '@angular/router';

export default [
  {
    path: '',
    loadComponent: () => import('./system-entity-manage.component').then(m => m.SystemEntityManageComponent),
    children: [
      {
        path: 'attachment-type-list',
        title: '代码表管理',
        data: { key: 'attachment-type-list' },
        loadComponent: () => import('./attachment-type-list/attachment-type-list.component').then(m => m.AttachmentTypeListComponent)
      },
      {
        path: 'city-region',
        title: '代码表管理',
        data: { key: 'city-region' },
        loadComponent: () => import('./city-region/city-region.component').then(m => m.CityRegionComponent)
      },
      {
        path: 'fraud-flag',
        title: '代码表管理',
        data: { key: 'fraud-flag' },
        loadComponent: () => import('./fraud-flag/fraud-flag.component').then(m => m.FraudFlagComponent)
      },
      {
        path: 'client-group-code',
        title: '代码表管理',
        data: { key: 'client-group-code' },
        loadComponent: () => import('./client-group-code/client-group-code.component').then(m => m.ClientGroupCodeComponent)
      },
      {
        path: 'overdue-flag',
        title: '代码表管理',
        data: { key: 'overdue-flag' },
        loadComponent: () => import('./overdue-flag/overdue-flag.component').then(m => m.OverdueFlagComponent)
      },
      {
        path: 'fraud-flag',
        title: '代码表管理',
        loadComponent: () => import('./fraud-flag/fraud-flag.component').then(m => m.FraudFlagComponent)
      },
      {
        path: 'client-group-code',
        title: '代码表管理',
        loadComponent: () => import('./client-group-code/client-group-code.component').then(m => m.ClientGroupCodeComponent)
      },
      {
        path: 'overdue-flag',
        title: '代码表管理',
        loadComponent: () => import('./overdue-flag/overdue-flag.component').then(m => m.OverdueFlagComponent)
      },
      { path: '', redirectTo: 'attachment-type-list', pathMatch: 'full' }
    ]
  }
] satisfies Route[];
