import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '批量转队列',
    data: { key: 'task-queue-transfer' },
    loadComponent: () => import('./task-queue-transfer.component').then(m => m.TaskQueueTransferComponent)
  }
] satisfies Route[];
