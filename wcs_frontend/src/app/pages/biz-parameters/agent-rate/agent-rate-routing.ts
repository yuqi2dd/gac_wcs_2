import { Route } from '@angular/router';

import { AgentRateComponent } from './agent-rate.component';

export default [
  {
    path: '',
    component: AgentRateComponent,
    title: '外包公司费率管理',
    data: { key: 'agent-rate' }
  }
] satisfies Route[];
