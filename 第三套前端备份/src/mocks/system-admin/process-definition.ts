import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

interface MockProcessNode {
  nodeDefKey: string;
  nodeDefNameCn: string;
  nodeDefNameEn: string;
  nodeSort: number;
  nodeDefDesc: string;
  nodePrivilege: string;
  apprPositionId: string;
  apprUserId: string;
}

interface MockProcessDefinition {
  procDefKey: string;
  procDefNameCn: string;
  procDefNameEn: string;
  nodeList: MockProcessNode[];
}

const positionOptions = [
  { positionId: 'OUT1000000', positionName: 'CBSG collection manager-1' },
  { positionId: 'OUT1010101', positionName: 'WriteOff Collection Team' },
  { positionId: 'DIS0000000', positionName: 'CBSG Collection Manager-4' }
];

const userByPosition: Record<string, Array<{ userId: string; userNameCn: string }>> = {
  OUT1000000: [
    { userId: 'A698958', userNameCn: '张主管' },
    { userId: 'A711111', userNameCn: '李经理' }
  ],
  OUT1010101: [
    { userId: 'A722222', userNameCn: '王专员' },
    { userId: 'A733333', userNameCn: '赵专员' }
  ],
  DIS0000000: [
    { userId: 'A744444', userNameCn: '陈审批' },
    { userId: 'A755555', userNameCn: '林审批' }
  ]
};

let processDefinitions: MockProcessDefinition[] = [
  {
    procDefKey: 'Proc_WaiveOff',
    procDefNameCn: '费用减免审批流程',
    procDefNameEn: 'Fee Waive-Off Process',
    nodeList: [
      {
        nodeDefKey: 'WO_CHECK_01',
        nodeDefNameCn: '初审',
        nodeDefNameEn: 'Check',
        nodeSort: 1,
        nodeDefDesc: '初审节点',
        nodePrivilege: 'Role',
        apprPositionId: 'OUT1000000',
        apprUserId: 'A698958'
      },
      {
        nodeDefKey: 'WO_APPROVE_02',
        nodeDefNameCn: '复审',
        nodeDefNameEn: 'Approve',
        nodeSort: 2,
        nodeDefDesc: '复审节点',
        nodePrivilege: 'Role',
        apprPositionId: 'DIS0000000',
        apprUserId: 'A744444'
      }
    ]
  },
  {
    procDefKey: 'Proc_StageTransfer',
    procDefNameCn: '转阶段审批流程',
    procDefNameEn: 'Stage Transfer Process',
    nodeList: [
      {
        nodeDefKey: 'ST_CHECK_01',
        nodeDefNameCn: '主管审批',
        nodeDefNameEn: 'Manager Check',
        nodeSort: 1,
        nodeDefDesc: '主管审批节点',
        nodePrivilege: 'Role',
        apprPositionId: 'OUT1010101',
        apprUserId: 'A722222'
      }
    ]
  }
];

const queryProcessDefinitions = http.get(`${localUrl}/process-definition/query`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: processDefinitions
  });
});

const createNode = http.post(`${localUrl}/process-definition/node/create`, async ({ request }) => {
  const body = (await request.json()) as {
    procDefKey: string;
    nodeDefKey: string;
    nodeDefNameCn?: string;
    nodeDefNameEn?: string;
    nodeDefDesc?: string;
  };

  const proc = processDefinitions.find(item => item.procDefKey === body.procDefKey);
  if (!proc) {
    return HttpResponse.json({ code: 404, message: 'ProcessDef not found', data: null }, { status: 200 });
  }

  const exists = processDefinitions.some(item => item.nodeList.some(node => node.nodeDefKey === body.nodeDefKey));
  if (exists) {
    return HttpResponse.json({ code: 400, message: 'NodeDef already exists', data: null }, { status: 200 });
  }

  const nextSort = (proc.nodeList.reduce((max, node) => Math.max(max, node.nodeSort || 0), 0) || 0) + 1;
  proc.nodeList.push({
    nodeDefKey: body.nodeDefKey,
    nodeDefNameCn: body.nodeDefNameCn || body.nodeDefKey,
    nodeDefNameEn: body.nodeDefNameEn || body.nodeDefKey,
    nodeSort: nextSort,
    nodeDefDesc: body.nodeDefDesc || '',
    nodePrivilege: 'Role',
    apprPositionId: positionOptions[0].positionId,
    apprUserId: ''
  });

  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const deleteNode = http.delete(`${localUrl}/process-definition/node/delete/:nodeDefKey`, ({ params }) => {
  const nodeDefKey = String(params['nodeDefKey'] || '');

  processDefinitions = processDefinitions.map(proc => ({
    ...proc,
    nodeList: proc.nodeList
      .filter(node => node.nodeDefKey !== nodeDefKey)
      .map((node, index) => ({ ...node, nodeSort: index + 1 }))
  }));

  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const updateNodePrivilege = http.put(`${localUrl}/process-definition/node/privilege/:nodeDefKey`, async ({ params, request }) => {
  const nodeDefKey = String(params['nodeDefKey'] || '');
  const body = (await request.json()) as { apprPositionId: string; apprUserId?: string | null };

  processDefinitions = processDefinitions.map(proc => ({
    ...proc,
    nodeList: proc.nodeList.map(node =>
      node.nodeDefKey === nodeDefKey
        ? {
            ...node,
            apprPositionId: body.apprPositionId,
            apprUserId: body.apprUserId || ''
          }
        : node
    )
  }));

  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const getPositionOptions = http.get(`${localUrl}/process-definition/position-options`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: positionOptions });
});

const getUserOptions = http.get(`${localUrl}/process-definition/user-options/:positionId`, ({ params }) => {
  const positionId = String(params['positionId'] || '');
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: userByPosition[positionId] || []
  });
});

export const processDefinition = [queryProcessDefinitions, createNode, deleteNode, updateNodePrivilege, getPositionOptions, getUserOptions];
