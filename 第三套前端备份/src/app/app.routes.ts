import { Route } from '@angular/router';

const routes: Route[] = [
  { path: '', redirectTo: '/login/login-form', pathMatch: 'full' },
  { path: 'blank', loadChildren: () => import('./layout/blank/blank-routing') },
  { path: 'login', data: { preload: true }, loadChildren: () => import('./pages/login/login-routing') },
  { path: 'default', data: { preload: true }, loadChildren: () => import('./layout/default/default-routing') },
  { path: 'except', loadChildren: () => import('./pages/except/except-routing') },
  { path: '**', redirectTo: '/except/except404' }
];

export const appRoutes: Route[] = routes;
