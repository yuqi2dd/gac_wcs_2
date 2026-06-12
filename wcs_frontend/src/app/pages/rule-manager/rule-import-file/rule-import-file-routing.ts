import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '规则文件上传管理',
    data: { key: 'rule-import-file' },
    loadComponent: () => import('./rule-import-file.component').then(c => c.RuleImportFileComponent)
  }
] satisfies Route[];
