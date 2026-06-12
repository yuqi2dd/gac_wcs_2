import { Route } from '@angular/router';

export default [
  {
    path: 'report-entity',
    title: '报表实体维护',
    data: { key: 'report-entity' },
    loadComponent: () => import('./report-entity/report-entity.component').then(m => m.ReportEntityComponent)
  },
  {
    path: 'report-type',
    title: '报表类型查看',
    data: { key: 'report-type' },
    loadComponent: () => import('./report-type/report-type.component').then(m => m.ReportTypeComponent)
  },
  {
    path: 'report-category',
    title: '报表大类查看',
    data: { key: 'report-category' },
    loadComponent: () => import('./report-category/report-category.component').then(m => m.ReportCategoryComponent)
  },
  {
    path: 'report-access-control',
    title: '报表权限查看',
    data: { key: 'report-access-control' },
    loadComponent: () => import('./report-access-control/report-access-control.component').then(m => m.ReportAccessControlComponent)
  },
  {
    path: 'report-define',
    title: '报表实体定义',
    data: { key: 'report-define' },
    loadComponent: () => import('./report-define/report-define.component').then(m => m.ReportDefineComponent)
  },
  {
    path: 'report-view',
    title: '报表数据查看',
    data: { key: 'report-data-view' },
    loadComponent: () => import('./report-view/report-view.component').then(m => m.ReportViewComponent)
  }
] satisfies Route[];
