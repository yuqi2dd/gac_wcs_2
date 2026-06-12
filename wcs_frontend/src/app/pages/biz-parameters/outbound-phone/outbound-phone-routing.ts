import { Route } from '@angular/router';

import { OutboundPhoneComponent } from './outbound-phone.component';

export default [
  {
    path: '',
    component: OutboundPhoneComponent,
    title: '外呼号码配置',
    data: { key: 'outbound-phone' }
  }
] satisfies Route[];
