import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const sample = [
  { type: '案件类型', functionButton: '信函发送处理', stage: null, taskList: null, post: null, sort: 4 },
  { type: '案件类型', functionButton: '提前结清试算', stage: null, taskList: null, post: null, sort: 5 },
  { type: '案件类型', functionButton: '提前结清试算', stage: null, taskList: 'CBSG Collection Manager-4', post: 'CBSG Collection Manager-4', sort: 15 },
  { type: '案件类型', functionButton: '并行催收申请', stage: null, taskList: 'Main', post: 'Main', sort: 123 },
  { type: '任务类型', functionButton: '并行催收申请', stage: '核销处理', taskList: null, post: null, sort: -2147483648 },
  { type: '任务类型', functionButton: '并行催收申请', stage: '电话催收', taskList: null, post: null, sort: -2147483648 },
  { type: 'Case Type', functionButton: 'Collection Letter', stage: null, taskList: null, post: null, sort: 4 },
  { type: 'Case Type', functionButton: 'E.T. Apply', stage: null, taskList: null, post: null, sort: 5 },
  { type: 'Case Type', functionButton: 'E.T. Apply', stage: null, taskList: 'CBSG Collection Manager-4', post: 'CBSG Collection Manager-4', sort: 15 },
  { type: 'Case Type', functionButton: 'Paralell Collection', stage: null, taskList: 'Main', post: 'Main', sort: 123 },
  { type: 'Task Type', functionButton: 'Paralell Collection', stage: 'Write_off', taskList: null, post: null, sort: -2147483648 },
  { type: 'Task Type', functionButton: 'Paralell Collection', stage: 'Phone_Collection', taskList: null, post: null, sort: -2147483648 }
];

const list = http.post(`${localUrl}/biz-parameters/operation-link/list`, async ({ request }) => {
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
  if (filters.functionButton) {
    items = items.filter(i => i.functionButton === filters.functionButton);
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

export const operationLink = [list];
