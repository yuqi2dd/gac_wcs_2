import { Route } from '@angular/router';

import { AccountQueryComponent } from './account-query.component';

export default [
  {
    path: '',
    component: AccountQueryComponent,
    title: '账户查询',
    data: { key: 'account-query' }
  }
] satisfies Route[];
