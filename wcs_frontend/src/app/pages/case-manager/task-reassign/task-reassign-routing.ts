import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '任务重分配',
    data: { key: 'task-reassign' },
    loadComponent: () => import('./task-reassign.component').then(m => m.TaskReassignComponent)
  }
] satisfies Route[];
