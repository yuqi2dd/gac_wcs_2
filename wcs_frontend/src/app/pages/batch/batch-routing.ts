import { Route } from '@angular/router';

export default [
  {
    path: 'batch-monitor',
    title: '批处理监控',
    data: { key: 'batch-monitor' },
    loadComponent: () => import('./batch-job-monitor/batch-job-monitor.component').then(m => m.BatchJobMonitorComponent)
  }
] satisfies Route[];
