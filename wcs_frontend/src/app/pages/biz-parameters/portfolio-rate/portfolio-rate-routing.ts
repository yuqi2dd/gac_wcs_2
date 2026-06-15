import { Route } from '@angular/router';

import { PortfolioRateComponent } from './portfolio-rate.component';

export default [
  {
    path: '',
    component: PortfolioRateComponent,
    title: 'Portfolio频率设置',
    data: { key: 'portfolio-rate' }
  }
] satisfies Route[];
