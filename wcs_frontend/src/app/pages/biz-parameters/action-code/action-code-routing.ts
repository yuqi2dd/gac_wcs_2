import { Route } from '@angular/router';

import { ActionCodeComponent } from './action-code.component';

export default [
  {
    path: '',
    component: ActionCodeComponent,
    title: '行动代码 ',
    data: { key: 'action-code' }
  }
] satisfies Route[];
