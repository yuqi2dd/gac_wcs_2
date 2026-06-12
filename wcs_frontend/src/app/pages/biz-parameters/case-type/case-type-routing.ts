import { Route } from '@angular/router';

import { CaseTypeComponent } from './case-type.component';

export default [
  {
    path: '',
    component: CaseTypeComponent,
    title: '案件类型配置',
    data: { key: 'case-type' }
  }
] satisfies Route[];
