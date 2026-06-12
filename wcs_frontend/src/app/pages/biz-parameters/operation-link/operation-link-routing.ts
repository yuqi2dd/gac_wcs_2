import { Route } from '@angular/router';

import { OperationLinkComponent } from './operation-link.component';

export default [
  {
    path: '',
    component: OperationLinkComponent,
    title: '功能按钮配置',
    data: { key: 'operation-link' }
  }
] satisfies Route[];
