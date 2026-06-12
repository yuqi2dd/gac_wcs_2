import { Route } from '@angular/router';

export default [
  {
    path: 'rule-query',
    loadChildren: () => import('./rule-query/rule-query-routing')
  },
  {
    path: 'rule-edit',
    loadChildren: () => import('./rule-edit/rule-edit-routing')
  },
  {
    path: 'rule-edit-detail',
    loadChildren: () => import('./rule-edit/rule-edit-detail/rule-edit-detail-routing')
  },
  {
    path: 'rule-edit-history',
    loadChildren: () => import('./rule-edit/rule-edit-history/rule-edit-history-routing')
  },
  {
    path: 'rule-edit-condition',
    loadChildren: () => import('./rule-edit/rule-edit-condition/rule-edit-condition-routing')
  },
  {
    path: 'rule-edit-table',
    loadChildren: () => import('./rule-edit/rule-edit-table/rule-edit-table-routing')
  },
  {
    path: 'rule-import-file',
    loadChildren: () => import('./rule-import-file/rule-import-file-routing')
  },
  {
    path: 'rule-import-file-result',
    loadChildren: () => import('./rule-import-file-result/rule-import-file-result-routing')
  },
  {
    path: 'rule-approve',
    loadChildren: () => import('./rule-approve/rule-approve-routing')
  },
  {
    path: 'rule-approve-detail',
    loadChildren: () => import('./rule-approve/rule-approve-detail/rule-approve-detail-routing')
  },
  {
    path: 'sms-rule',
    loadChildren: () => import('./sms-rule/sms-rule-routing')
  },
  {
    path: 'letter-rule',
    loadChildren: () => import('./letter-rule/letter-rule-routing')
  },
  {
    path: 'push-rule',
    loadChildren: () => import('./push-rule/push-rule-routing')
  },
  {
    path: 'rule-detail-view',
    loadChildren: () => import('./rule-query/rule-detail-view/rule-detail-view-routing')
  },
  {
    path: 'rule-table-view',
    loadChildren: () => import('./rule-query/rule-table-view/rule-table-view-routing')
  }
] satisfies Route[];
