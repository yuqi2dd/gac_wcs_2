import { Route } from '@angular/router';

export default [
  {
    path: '',
    title: '审批件处理',
    data: { key: 'case-approve' },
    loadComponent: () => import('./case-approve.component').then(c => c.CaseApproveComponent)
  },
  {
    path: 'waiveoff-approve',
    title: '审批件处理详情',
    data: { key: 'waiveoff-approve-detail' },
    loadComponent: () => import('./waiveoff-approve/waiveoff-approve.component').then(c => c.WaiveoffApproveComponent)
  },
  {
    path: 'agentRate-approve',
    title: '审批件处理详情',
    data: { key: 'agentRate-approve-detail' },
    loadComponent: () => import('./agentRate-approve/agentRate-approve.component').then(c => c.AgentRateApproveComponent)
  },
  {
    path: 'delayCase-approve',
    title: '审批件处理详情',
    data: { key: 'delayCase-approve-detail' },
    loadComponent: () => import('./delayCase-approve/delayCase-approve.component').then(c => c.DelayCaseApproveComponent)
  },
  {
    path: 'stageTransfer-approve',
    title: '审批件处理详情',
    data: { key: 'stageTransfer-approve-detail' },
    loadComponent: () => import('./stageTransfer-approve/stageTransfer-approve.component').then(c => c.StageTransferApproveComponent)
  },
  {
    path: 'transmitCase-approve',
    title: '审批件处理详情',
    data: { key: 'transmitCase-approve-detail' },
    loadComponent: () => import('./transmitCase-approve/transmitCase-approve.component').then(c => c.transmitCaseApproveComponent)
  },
  {
    path: 'rentalOverInst-approve',
    title: '审批件处理详情',
    data: { key: 'rentalOverInst-approve-detail' },
    loadComponent: () => import('./rentalOverInst-approve/rentalOverInst-approve.component').then(c => c.rentalOverInstApproveComponent)
  },
  {
    path: 'rentalInst-approve',
    title: '审批件处理详情',
    data: { key: 'rentalInst-approve-detail' },
    loadComponent: () => import('./rentalInst-approve/rentalInst-approve.component').then(c => c.rentalInstApproveComponent)
  },
  {
    path: 'batchwaive-approve',
    title: '审批件处理详情',
    data: { key: 'batchwaive-approve-detail' },
    loadComponent: () => import('./batchwaive-approve/batchwaive-approve.component').then(c => c.batchwaiveApproveComponent)
  }
] satisfies Route[];
