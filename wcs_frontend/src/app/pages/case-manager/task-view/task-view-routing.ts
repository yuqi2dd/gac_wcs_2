import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '任务详情',
    data: { key: 'task-view' },
    loadComponent: () => import('./task-view.component').then(m => m.TaskViewComponent)
  }
] satisfies Route[];
