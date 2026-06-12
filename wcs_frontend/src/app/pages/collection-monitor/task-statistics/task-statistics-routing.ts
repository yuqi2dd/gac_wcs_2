import { Route } from '@angular/router';

import { TaskStatisticsComponent } from './task-statistics.component';

export default [
  {
    path: '',
    component: TaskStatisticsComponent,
    title: '催收任务统计',
    data: { key: 'task-statistics' }
  }
] satisfies Route[];
