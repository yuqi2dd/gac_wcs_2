import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '案件代管设置',
    data: { key: 'case-entrustment-setting' },
    loadComponent: () => import('./case-entrustment-setting.component').then(m => m.CaseEntrustmentSettingComponent)
  }
] satisfies Route[];
