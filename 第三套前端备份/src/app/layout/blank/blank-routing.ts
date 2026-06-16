import { Route } from '@angular/router';

import { BlankComponent } from './blank.component';

export default [
  {
    path: '',
    component: BlankComponent,
    data: { key: 'blank', shouldDetach: 'no' },
    children: [
      {
        path: 'global-loading',
        title: 'loading',
        data: { key: 'global-loading', shouldDetach: 'no' },
        loadComponent: () => import('../../shared/components/global-loading/global-loading.component').then(m => m.GlobalLoadingComponent)
      }
    ]
  }
] satisfies Route[];
