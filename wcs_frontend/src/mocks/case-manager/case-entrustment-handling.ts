import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const queryEntrustmentHandling = http.post(`${localUrl}/case-entrustment-handling/query`, async ({ request }) => {
  const body = (await request.json()) as { page?: number; size?: number };
  const page = body?.page ?? 1;
  const size = body?.size ?? 10;
  const items = [
    {
      taskId: 'EH-001',
      caseId: 'CASE-001',
      accountId: 'A-10001',
      customerName: '客户甲',
      customerIdNo: 'ID-10001',
      phone: '13800000001',
      overdueDays: 12,
      stateNme: '广东',
      cityNme: '深圳',
      taskCategoryId: 'CAT-001',
      taskCategoryName: 'Phone Collection',
      userId: 'user01',
      positionId: 'POS-001',
      isEntrustment: 'Y',
      mandataryUser: 'user99'
    },
    {
      taskId: 'EH-002',
      caseId: 'CASE-002',
      accountId: 'A-10002',
      customerName: '客户乙',
      customerIdNo: 'ID-10002',
      phone: '13800000002',
      overdueDays: 5,
      stateNme: '上海',
      cityNme: '上海',
      taskCategoryId: 'CAT-002',
      taskCategoryName: 'Phone Collection',
      userId: 'user02',
      positionId: 'POS-002',
      isEntrustment: 'Y',
      mandataryUser: 'user88'
    }
  ];

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      taskList: {
        items,
        total: items.length,
        page,
        size,
        pages: 1,
        first: true,
        last: true
      }
    }
  });
});

export const caseEntrustmentHandling = [queryEntrustmentHandling];
