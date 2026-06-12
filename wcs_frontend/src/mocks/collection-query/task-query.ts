import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const sampleItems = [
  {
    rownum: 1,
    taskId: 'task-1001',
    caseId: 'case-1001',
    customerName: 'Customer A',
    accountId: '115961',
    createTime: '2026-02-20',
    overdueDD: 12,
    appointDate: '2026-03-01',
    ptpResult: 'N',
    lastCollectionCode: 'ACT01',
    lastUpdateTime: '2026-02-28',
    status: '0300',
    handler: 'collectorA'
  },
  {
    rownum: 2,
    taskId: 'task-1002',
    caseId: 'case-1002',
    customerName: 'Customer B',
    accountId: '116875',
    createTime: '2026-02-18',
    overdueDD: 35,
    appointDate: '2026-03-02',
    ptpResult: 'Y',
    lastCollectionCode: 'ACT09',
    lastUpdateTime: '2026-02-27',
    status: '0100',
    handler: 'collectorB'
  }
];

const taskQueryList = http.post(`${localUrl}/taskquery/list`, async ({ request }) => {
  const body = (await request.json()) as any;
  const page = body?.page || 1;
  const size = body?.size || 10;

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      type: body?.filters?.userGroupMode || 'userMode',
      userGroupMode: body?.filters?.userGroupMode || 'userMode',
      firstOrder: body?.filters?.firstOrderField || '',
      firstSort: body?.filters?.firstSort || '',
      secondOrder: body?.filters?.secondOrderField || '',
      secondSort: body?.filters?.secondSort || '',
      taskCategoryList: [{ taskCategoryId: 'RAMG_01-30' }, { taskCategoryId: 'RAMG_31-60' }],
      taskList: {
        items: sampleItems,
        total: sampleItems.length,
        page,
        size,
        pages: 1,
        first: true,
        last: true
      },
      rownumTaskList: sampleItems.map((item, index) => ({ rownum: index + 1, taskId: item.taskId }))
    }
  });
});

const taskQueryExport = http.post(`${localUrl}/taskquery/export`, async () => {
  const csv = [
    'taskId,customerName,accountId,createTime,overdueDD,appointDate,ptp,lastCollectionCode,lastUpdateTime,status,handler',
    'task-1001,Customer A,115961,2026-02-20,12,2026-03-01,N,ACT01,2026-02-28,0300,collectorA',
    'task-1002,Customer B,116875,2026-02-18,35,2026-03-02,Y,ACT09,2026-02-27,0100,collectorB'
  ].join('\n');

  return new HttpResponse(csv, {
    headers: {
      'Content-Type': 'text/csv; charset=utf-8'
    }
  });
});

export const taskQuery = [taskQueryList, taskQueryExport];
