import { Route } from '@angular/router';

export default [
  { path: '', redirectTo: 'model-type', pathMatch: 'full' },
  {
    path: 'model-type',
    title: 'systemAdmin.modelType.routeTitle',
    data: { key: 'model-type' },
    loadComponent: () => import('./model-type/model-type.component').then(m => m.ModelTypeComponent)
  },
  {
    path: 'model',
    title: 'systemAdmin.model.routeTitle',
    data: { key: 'model' },
    loadComponent: () => import('./model/model.component').then(m => m.ModelComponent)
  },
  {
    path: 'system-param',
    title: 'systemAdmin.systemParam.routeTitle',
    data: { key: 'system-param' },
    loadComponent: () => import('./system-param/system-param.component').then(m => m.SystemParamComponent)
  },
  {
    path: 'process-definition',
    title: 'systemAdmin.processDefinition.routeTitle',
    data: { key: 'process-definition' },
    loadComponent: () => import('./process-definition/process-definition.component').then(m => m.ProcessDefinitionComponent)
  },
  {
    path: 'sensitive-operation',
    title: '敏感操作管理',
    data: { key: 'sensitive-operation' },
    loadComponent: () => import('./sensitive-operation/sensitive-operation.component').then(m => m.SensitiveOperationComponent)
  }
] satisfies Route[];
