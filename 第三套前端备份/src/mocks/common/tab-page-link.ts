import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const sample = [
  { type: '任务类型', caseTab: '诉讼信息维护', stage: null, taskList: null, post: null, sort: 7 },
  { type: '任务类型', caseTab: '审批进度', stage: null, taskList: null, post: null, sort: 8 },
  { type: '任务类型', caseTab: '还款计划', stage: null, taskList: null, post: null, sort: 9 },
  { type: '任务类型', caseTab: '扣款流水', stage: null, taskList: null, post: null, sort: 10 },
  { type: '任务类型', caseTab: '诉讼信息', stage: null, taskList: null, post: null, sort: 11 },

  { type: 'Case Type', caseTab: 'Collection History', stage: null, taskList: null, post: null, sort: 1 },
  { type: 'Case Type', caseTab: 'Case Information', stage: null, taskList: null, post: null, sort: 2 },
  { type: 'Case Type', caseTab: 'Collection Tracing', stage: null, taskList: null, post: null, sort: 2 },
  { type: 'Case Type', caseTab: 'Loan Accounts', stage: null, taskList: null, post: null, sort: 3 },
  { type: 'Case Type', caseTab: 'Customer Info', stage: null, taskList: null, post: null, sort: 4 },

  { type: 'Task Type', caseTab: 'Case Information', stage: null, taskList: null, post: null, sort: 1 },
  { type: 'Task Type', caseTab: 'Collection History', stage: null, taskList: null, post: null, sort: 2 },
  { type: 'Task Type', caseTab: 'Customer Info', stage: null, taskList: null, post: null, sort: 3 },
  { type: 'Task Type', caseTab: 'Loan Accounts', stage: null, taskList: null, post: null, sort: 4 },
  { type: 'Task Type', caseTab: 'Transaction Log', stage: null, taskList: null, post: null, sort: 5 }
];

const list = http.post(`${localUrl}/biz-parameters/tab-page-link/list`, async ({ request }) => {
  const body = await request.json();
  const { pageIndex = 1, pageSize = 10, filters = {} } = body || ({} as any);

  let items = sample;
  if (filters.type) {
    items = items.filter(i => i.type === filters.type);
  }
  if (filters.post) {
    items = items.filter(i => i.post === filters.post);
  }
  if (filters.stage) {
    items = items.filter(i => i.stage === filters.stage);
  }
  if (filters.caseTab) {
    items = items.filter(i => i.caseTab === filters.caseTab);
  }

  const start = (pageIndex - 1) * pageSize;
  const pageItems = items.slice(start, start + pageSize);

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      items: pageItems,
      total: items.length,
      page: pageIndex,
      size: pageSize,
      pages: Math.ceil(items.length / pageSize),
      first: pageIndex === 1,
      last: start + pageSize >= items.length
    }
  });
});

export const tabPageLink = [list];
