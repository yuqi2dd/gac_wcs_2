import { Route } from '@angular/router';

export default [
  {
    path: 'operation-link',
    loadChildren: () => import('./operation-link/operation-link-routing')
  },
  {
    path: 'tab-page-link',
    title: '案件Tab页配置',
    loadChildren: () => import('./tab-page-link/tab-page-link-routing')
  },
  {
    path: 'case-type',
    title: '案件类型配置',
    loadChildren: () => import('./case-type/case-type-routing')
  },
  {
    path: 'system-entity-manage',
    title: '代码表管理',
    loadChildren: () => import('./system-entity-manage/system-entity-manage-routing')
  },
  {
    path: 'collection-que-define',
    title: '任务类型配置',
    loadChildren: () => import('./collection-que-define/collection-que-define-routing')
  }
] satisfies Route[];
