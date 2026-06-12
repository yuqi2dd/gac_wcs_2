import { Route } from '@angular/router';

export default [
  {
    path: 'file-template',
    title: '文档模板',
    data: { key: 'file-template' },
    loadComponent: () => import('@app/pages/template/file-template/file-template.component').then(m => m.FileTemplateComponent)
  },
  {
    path: 'template-auth',
    title: '模板权限',
    data: { key: 'template-auth' },
    loadComponent: () => import('@app/pages/template/template-auth/template-auth.component').then(m => m.TemplateAuthComponent)
  },
  {
    path: 'text-template',
    title: '文本模板',
    data: { key: 'text-template' },
    loadComponent: () => import('@app/pages/template/text-template/text-template.component').then(m => m.TextTemplateComponent)
  }
] satisfies Route[];
