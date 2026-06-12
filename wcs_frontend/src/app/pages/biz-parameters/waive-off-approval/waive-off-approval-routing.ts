import { Route } from '@angular/router';

import { WaiveOffApprovalComponent } from './waive-off-approval.component';

export default [
  {
    path: '',
    component: WaiveOffApprovalComponent,
    title: '费用减免配置',
    data: { key: 'waive-off-approval' }
  }
] satisfies Route[];
