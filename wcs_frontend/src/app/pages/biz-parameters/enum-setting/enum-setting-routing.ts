import { Route } from '@angular/router';
import { EnumSettingComponent } from './enum-setting.component';

export default [
  {
    path: '',
    component: EnumSettingComponent,
    title: '枚举值管理',
    data: { key: 'enum-setting' }
  }
] satisfies Route[];
