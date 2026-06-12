import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '规则编辑列表',
    data: { key: 'rule-edit' },
    loadComponent: () => import('./rule-test-script.component').then(c => c.RuleTestScriptComponent)
  }
] satisfies Route[];
