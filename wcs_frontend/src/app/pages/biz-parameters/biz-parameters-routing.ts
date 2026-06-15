import { Route } from '@angular/router';

export default [
  {
    path: 'city-region',
    title: '城市区域映射管理',
    loadComponent: () => import('./system-entity-manage/city-region/city-region.component').then(m => m.CityRegionComponent)
  },
  {
    path: 'account-event-code',
    title: '会计事件配置',
    loadChildren: () => import('./account-event-code/account-event-code-routing')
  },
  {
    path: 'portfolio-rate',
    title: 'Portfolio频率设置',
    loadChildren: () => import('./portfolio-rate/portfolio-rate-routing')
  },
  {
    path: 'cs-user-area',
    title: '专员区域管理',
    loadChildren: () => import('./cs-user-area/cs-user-area-routing')
  },
  {
    path: 'agent-rate',
    title: '外包公司费率管理',
    loadChildren: () => import('./agent-rate/agent-rate-routing')
  },
  {
    path: 'outbound-phone',
    title: '外呼号码配置',
    loadChildren: () => import('./outbound-phone/outbound-phone-routing')
  },
  {
    path: 'operation-link',
    title: '功能按钮配置',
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
    path: 'collection-code',
    title: '催收代码管理',
    loadChildren: () => import('./collection-code/collection-code-routing')
  },
  {
    path: 'collection-que-define',
    title: '任务类型配置',
    loadChildren: () => import('./collection-que-define/collection-que-define-routing')
  }
] satisfies Route[];
