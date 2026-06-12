import { Route } from '@angular/router';

import { CaseQueryComponent } from './case-query.component';

export default [
  {
    path: '',
    component: CaseQueryComponent,
    title: '全量案件查询',
    data: { key: 'case-query' }
  }
] satisfies Route[];
