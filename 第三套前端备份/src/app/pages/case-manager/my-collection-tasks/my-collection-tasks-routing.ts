import { Route } from '@angular/router';

import { MytaskQueryComponent } from './my-collection-tasks.component';

export default [
  {
    path: '',
    component: MytaskQueryComponent,
    title: '任务处理',
    data: { key: 'my-collection-tasks' }
  }
] satisfies Route[];
