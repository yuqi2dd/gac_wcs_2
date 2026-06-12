import { Route } from '@angular/router';

import { CollectionQueDefineComponent } from './collection-que-define.component';

export default [
  {
    path: '',
    component: CollectionQueDefineComponent,
    title: '任务类型配置',
    data: { key: 'collection-que-define' }
  }
] satisfies Route[];
