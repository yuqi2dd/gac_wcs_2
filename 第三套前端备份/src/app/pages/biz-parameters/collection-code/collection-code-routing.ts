import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '催收代码管理',
    loadComponent: () => import('./collection-code.component').then(m => m.CollectionCodeComponent)
  }
] satisfies Route[];
