import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '专员区域管理',
    loadComponent: () => import('./cs-user-area.component').then(m => m.CsUserAreaComponent)
  }
] satisfies Route[];
