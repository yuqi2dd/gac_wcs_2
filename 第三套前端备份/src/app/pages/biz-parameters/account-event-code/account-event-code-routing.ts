import { Route } from '@angular/router';

import { AccountEventCodeComponent } from './account-event-code.component';

export default [
  {
    path: '',
    component: AccountEventCodeComponent,
    title: '会计事件配置',
    data: { key: 'account-event-code' }
  }
] satisfies Route[];
