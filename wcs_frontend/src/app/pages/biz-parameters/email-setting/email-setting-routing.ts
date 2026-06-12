import { Route } from '@angular/router';
import { EmailSettingComponent } from './email-setting.component';

export default [
  {
    path: '',
    component: EmailSettingComponent,
    title: '邮箱管理',
    data: { key: 'email-setting' }
  }
] satisfies Route[];
