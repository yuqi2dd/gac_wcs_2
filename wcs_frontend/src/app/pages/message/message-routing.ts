import { Route } from '@angular/router';

export default [
  {
    path: 'message-management',
    title: '消息管理',
    data: { key: 'message-management' },
    loadComponent: () => import('@app/pages/message/message-management/message-management.component').then(m => m.MessageManagementComponent)
  },
  {
    path: 'notice-management',
    title: '公告管理',
    data: { key: 'notice-management' },
    loadComponent: () => import('@app/pages/message/notice-management/notice-management.component').then(m => m.NoticeManagementComponent)
  }
] satisfies Route[];
