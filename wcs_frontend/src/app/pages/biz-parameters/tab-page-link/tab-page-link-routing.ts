import { Route } from '@angular/router';

import { TabPageLinkComponent } from './tab-page-link.component';

export default [
  {
    path: '',
    component: TabPageLinkComponent,
    title: '案件Tab页配置',
    data: { key: 'tab-page-link' }
  }
] satisfies Route[];
