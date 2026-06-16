import { Route } from '@angular/router';

import { HomeComponent } from './home.component';

export default [
  {
    path: '',
    component: HomeComponent,
    title: '首页',
    data: { key: 'home' }
  }
] satisfies Route[];
