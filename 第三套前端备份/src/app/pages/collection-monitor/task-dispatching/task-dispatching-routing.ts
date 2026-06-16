import { Route } from '@angular/router';

import { TaskDispatchingComponent } from './task-dispatching.component';

export default [
  {
    path: '',
    component: TaskDispatchingComponent,
    title: '催收任务分布',
    data: { key: 'task-dispatching' }
  }
] satisfies Route[];
