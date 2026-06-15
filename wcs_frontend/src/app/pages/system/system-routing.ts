import { Route } from '@angular/router';

export default [
  { path: '', redirectTo: 'position', pathMatch: 'full' },
  { path: 'user', title: '用户管理', data: { key: 'user' }, loadComponent: () => import('./user/user.component').then(m => m.UserComponent) },
  { path: 'position', title: '岗位管理', data: { key: 'position' }, loadComponent: () => import('./position/position.component').then(m => m.PositionComponent) },
  {
    path: 'position-user',
    title: '岗位用户配置',
    data: { key: 'position-user' },
    loadComponent: () => import('./position-user/position-user.component').then(m => m.PositionUserComponent)
  },
  {
    path: 'position-role',
    title: '岗位角色配置',
    data: { key: 'position-role' },
    loadComponent: () => import('./position-role/position-role.component').then(m => m.PositionRoleComponent)
  },
  {
    path: 'category-position',
    title: '队列岗位权重',
    data: { key: 'category-position' },
    loadComponent: () => import('./category-position/category-position.component').then(m => m.CategoryPositionComponent)
  },
  {
    path: 'field-city',
    title: '实地工作区域管理',
    data: { key: 'field-city', mappingType: 'FIELD', menuTitle: '实地工作区域管理', sideTitleKey: '实地工作区域映射' },
    loadComponent: () => import('./field-city/field-city.component').then(m => m.FieldCityComponent)
  },
  {
    path: 'controller-city',
    title: '征信员工作区域管理',
    data: { key: 'controller-city', mappingType: 'CONTROLLER', menuTitle: '征信员工作区域管理', sideTitleKey: '征信员工作区域映射' },
    loadComponent: () => import('./field-city/field-city.component').then(m => m.FieldCityComponent)
  },
  { path: 'role-manager', title: '角色管理', data: { key: 'role-manager' }, loadComponent: () => import('./role/role.component').then(m => m.RoleComponent) },
  {
    path: 'logon-his',
    title: '用户登录日志',
    data: { key: 'logon-his' },
    loadComponent: () => import('./logon-his/logon-his.component').then(m => m.LogonHisComponent)
  },
  {
    path: 'role-model/:roleId',
    title: '角色模块配置',
    data: { key: 'role-model' },
    loadComponent: () => import('./role/role-model/role-model.component').then(m => m.RoleModelComponent)
  }
] satisfies Route[];
