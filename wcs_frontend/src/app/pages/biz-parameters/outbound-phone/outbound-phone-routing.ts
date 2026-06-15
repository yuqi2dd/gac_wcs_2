import { Route } from '@angular/router';

import { OutboundPhoneComponent } from './outbound-phone.component';

export default [
  {
    path: '',
    component: OutboundPhoneComponent,
    title: '\u5916\u547c\u53f7\u7801\u914d\u7f6e',
    data: { key: 'outbound-phone' }
  }
] satisfies Route[];
