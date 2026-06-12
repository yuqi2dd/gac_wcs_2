import { Route } from '@angular/router';

export default [
  {
    path: 'my-collection-tasks',
    loadChildren: () => import('./my-collection-tasks/my-collection-tasks-routing')
  },
  {
    path: 'case-approve',
    loadChildren: () => import('./case-approve/case-approve-routing')
  },
  {
    path: 'task-view/:accountId/:caseId/:taskId',
    loadChildren: () => import('./task-view/task-view-routing')
  },
  {
    path: 'task-queue-transfer',
    loadChildren: () => import('./task-queue-transfer/task-queue-transfer-routing')
  },
  {
    path: 'task-reassign',
    loadChildren: () => import('./task-reassign/task-reassign-routing')
  },
  {
    path: 'case-entrustment-setting',
    title: '案件代管设置',
    data: { key: 'case-entrustment-setting' },
    loadComponent: () => import('./case-entrustment-setting/case-entrustment-setting.component').then(m => m.CaseEntrustmentSettingComponent)
  },
  {
    path: 'case-entrustment-handling',
    title: '代管案件处理',
    data: { key: 'case-entrustment-handling' },
    loadComponent: () => import('./case-entrustment-handling/case-entrustment-handling.component').then(m => m.CaseEntrustmentHandlingComponent)
  }
] satisfies Route[];
