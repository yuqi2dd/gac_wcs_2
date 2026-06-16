import { Route } from '@angular/router';

export default [
  {
    path: 'user-task-monitor',
    loadChildren: () => import('./user-task-monitor/user-task-monitor-routing')
  },
  {
    path: 'progress-trend',
    loadChildren: () => import('./progress-trend/progress-trend-routing')
  },
  {
    path: 'task-dispatching',
    loadChildren: () => import('./task-dispatching/task-dispatching-routing')
  },
  {
    path: 'task-statistics',
    loadChildren: () => import('./task-statistics/task-statistics-routing')
  }
] satisfies Route[];
