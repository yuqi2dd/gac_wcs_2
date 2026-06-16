import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '规则文件预览与导入',
    data: { key: 'rule-import-file-result' },
    loadComponent: () => import('./rule-import-file-result.component').then(c => c.RuleImportFileResultComponent)
  }
] satisfies Route[];
