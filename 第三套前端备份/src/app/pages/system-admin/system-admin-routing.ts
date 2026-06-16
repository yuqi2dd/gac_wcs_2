import { Route } from '@angular/router';

export default [
  { path: '', redirectTo: 'model-type', pathMatch: 'full' },
  {
    path: 'model-type',
    title: '模块类型管理',
    data: { key: 'model-type' },
    loadComponent: () => import('./model-type/model-type.component').then(m => m.ModelTypeComponent)
  },
  {
    path: 'model',
    title: '模块管理',
    data: { key: 'model' },
    loadComponent: () => import('./model/model.component').then(m => m.ModelComponent)
  },
  {
    path: 'system-param',
    title: '系统参数管理',
    data: { key: 'system-param' },
    loadComponent: () => import('./system-param/system-param.component').then(m => m.SystemParamComponent)
  },
  {
    path: 'process-definition',
    title: '审批流程定义',
    data: { key: 'process-definition' },
    loadComponent: () => import('./process-definition/process-definition.component').then(m => m.ProcessDefinitionComponent)
  },
  {
    path: 'sensitive-operation',
    title: '敏感操作管理',
    data: { key: 'sensitive-operation' },
    loadComponent: () => import('./sensitive-operation/sensitive-operation.component').then(m => m.SensitiveOperationComponent)
  },
  {
    path: 'maintain-history',
    title: '参数维护日志',
    data: { key: 'maintain-history' },
    loadComponent: () => import('./maintain-history/maintain-history.component').then(m => m.MaintainHistoryComponent)
  },
  {
    path: 'terminal-user',
    title: '终端用户管理',
    data: { key: 'terminal-user' },
    loadComponent: () => import('./terminal-user/terminal-user.component').then(m => m.TerminalUserComponent)
  }
] satisfies Route[];
