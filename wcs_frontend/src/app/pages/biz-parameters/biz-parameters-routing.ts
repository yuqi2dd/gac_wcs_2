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
    path: 'action-code',
    title: '行动代码 ',
    loadChildren: () => import('./action-code/action-code-routing')
  },
  {
    path: 'outbound-phone',
    title: '外呼号码配置',
    loadChildren: () => import('./outbound-phone/outbound-phone-routing')
  },
  {
    path: 'waive-off-approval',
    title: '费用减免配置',
    loadChildren: () => import('./waive-off-approval/waive-off-approval-routing')
  },
  {
    path: 'collection-que-define',
    title: '任务类型配置',
    loadChildren: () => import('./collection-que-define/collection-que-define-routing')
  },
  {
    path: 'email-setting',
    title: '邮箱管理',
    loadChildren: () => import('./email-setting/email-setting-routing')
  },
  {
    path: 'enum-setting',
    title: '枚举值管理',
    loadChildren: () => import('./enum-setting/enum-setting-routing')
  }
] satisfies Route[];
