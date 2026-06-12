import { Route } from '@angular/router';

import { UserTaskMonitorComponent } from './user-task-monitor.component';

export default [
  {
    path: '',
    component: UserTaskMonitorComponent,
    title: '实时催款查看',
    data: { key: 'user-task-monitor' }
  }
] satisfies Route[];
