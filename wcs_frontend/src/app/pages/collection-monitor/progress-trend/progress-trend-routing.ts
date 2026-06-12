import { Route } from '@angular/router';

import { ProgressTrendComponent } from './progress-trend.component';

export default [
  {
    path: '',
    component: ProgressTrendComponent,
    title: '实时催收趋势',
    data: { key: 'progress-trend' }
  }
] satisfies Route[];