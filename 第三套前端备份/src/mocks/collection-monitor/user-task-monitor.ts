import { http, HttpResponse } from 'msw';

import { localUrl } from '@env/environment';

const positions = http.get(`${localUrl}/task/monitor/user-task-monitor/positions`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: [
      { id: 'COL001', name: 'North Collection Team' },
      { id: 'COL002', name: 'South Collection Team' }
    ]
  });
});

const users = http.get(`${localUrl}/task/monitor/user-task-monitor/users`, ({ request }) => {
  const url = new URL(request.url);
  const positionId = url.searchParams.get('positionId');
  const userMap: Record<string, Array<{ id: string; name: string }>> = {
    COL001: [
      { id: 'amy', name: 'Amy Wang' },
      { id: 'ben', name: 'Ben Lin' }
    ],
    COL002: [
      { id: 'cindy', name: 'Cindy Chen' },
      { id: 'david', name: 'David Wu' }
    ]
  };

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: positionId ? userMap[positionId] ?? [] : []
  });
});

const query = http.post(`${localUrl}/task/monitor/user-task-monitor/query`, async ({ request }) => {
  const body = (await request.json()) as { positionId?: string; userId?: string };

  const allRows = [
    {
      id: 'M1|COL001|ALL',
      taskCategoryName: 'M1 Bucket',
      positionId: 'COL001',
      positionName: 'North Collection Team',
      userId: null,
      userName: null,
      totalOdAmt: 1850000,
      residueTotalAmt: 1260000,
      processed: 46,
      untreated: 18
    },
    {
      id: 'M2|COL001|ALL',
      taskCategoryName: 'M2 Bucket',
      positionId: 'COL001',
      positionName: 'North Collection Team',
      userId: null,
      userName: null,
      totalOdAmt: 980000,
      residueTotalAmt: 710000,
      processed: 29,
      untreated: 11
    },
    {
      id: 'M1|COL001|amy',
      taskCategoryName: 'M1 Bucket',
      positionId: 'COL001',
      positionName: 'North Collection Team',
      userId: 'amy',
      userName: 'Amy Wang',
      totalOdAmt: 920000,
      residueTotalAmt: 610000,
      processed: 22,
      untreated: 8
    },
    {
      id: 'M1|COL001|ben',
      taskCategoryName: 'M1 Bucket',
      positionId: 'COL001',
      positionName: 'North Collection Team',
      userId: 'ben',
      userName: 'Ben Lin',
      totalOdAmt: 930000,
      residueTotalAmt: 650000,
      processed: 24,
      untreated: 10
    },
    {
      id: 'M1|COL002|ALL',
      taskCategoryName: 'M1 Bucket',
      positionId: 'COL002',
      positionName: 'South Collection Team',
      userId: null,
      userName: null,
      totalOdAmt: 1430000,
      residueTotalAmt: 1010000,
      processed: 34,
      untreated: 14
    },
    {
      id: 'M1|COL002|cindy',
      taskCategoryName: 'M1 Bucket',
      positionId: 'COL002',
      positionName: 'South Collection Team',
      userId: 'cindy',
      userName: 'Cindy Chen',
      totalOdAmt: 780000,
      residueTotalAmt: 520000,
      processed: 18,
      untreated: 7
    }
  ];

  const filteredRows = allRows.filter(row => {
    if (body.positionId && row.positionId !== body.positionId) {
      return false;
    }
    if (body.userId) {
      return row.userId === body.userId;
    }
    return row.userId === null;
  });

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: filteredRows
  });
});

export const userTaskMonitorMock = [positions, users, query];