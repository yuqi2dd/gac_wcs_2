import { Route } from '@angular/router';

import { TaskQueryComponent } from './task-query.component';

export default [
  {
    path: '',
    component: TaskQueryComponent,
    title: '催收任务查询',
    data: { key: 'task-query' }
  }
] satisfies Route[];
