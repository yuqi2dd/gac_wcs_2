import { http, HttpResponse } from 'msw';

import { localUrl } from '@env/environment';

const tree = [
  {
    id: 'RSST',
    name: 'Default Report',
    type: 'CATEGORY',
    children: [
      { id: '1000', name: 'Collector Ranking Report', type: 'TYPE', children: [] },
      { id: '1001', name: 'Repayment Ratio Report', type: 'TYPE', children: [] }
    ]
  },
  {
    id: 'CGBS',
    name: 'Car Group',
    type: 'CATEGORY',
    children: [{ id: '1002', name: 'Outsource Report', type: 'TYPE', children: [] }]
  }
];

const collectionOrgList = [
  { value: '0001', label: 'Collection Org A' },
  { value: '0002', label: 'Collection Org B' }
];

const reportMap: Record<string, any[]> = {
  '1000': [
    {
      reportNumber: '40000000',
      reportName: 'TEST Report',
      reportTypeId: '1000',
      reportCategoryId: 'RSST',
      params: ['beginDate', 'endDate']
    }
  ],
  '1001': [
    {
      reportNumber: '20240101',
      reportName: 'Repayment Ratio Summary',
      reportTypeId: '1001',
      reportCategoryId: 'RSST',
      params: ['beginDate', 'endDate']
    }
  ],
  '1002': [
    {
      reportNumber: '20210728',
      reportName: 'Collection Task Detail Report',
      reportTypeId: '1002',
      reportCategoryId: 'CGBS',
      params: ['beginDate', 'endDate', 'collectionOrg']
    }
  ]
};

const reportDataInit = http.get(`${localUrl}/reportdataview/init`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: { tree, collectionOrgList }
  });
});

const reportDataReports = http.get(`${localUrl}/reportdataview/reports`, ({ request }) => {
  const url = new URL(request.url);
  const reportTypeId = url.searchParams.get('reportTypeId') || '';
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: { reports: reportMap[reportTypeId] || [] }
  });
});

const reportDataQuery = http.post(`${localUrl}/reportdataview/query`, async ({ request }) => {
  const body = (await request.json()) as { reportNumber?: string; pageIndex?: number; pageSize?: number };
  const reportNumber = body.reportNumber || '';
  const pageIndex = body.pageIndex && body.pageIndex > 0 ? body.pageIndex : 1;
  const pageSize = body.pageSize && body.pageSize > 0 ? body.pageSize : 10;
  const columns = ['col1', 'col2', 'col3'];
  const allRows = [
    { col1: reportNumber, col2: 'VALUE-1', col3: 'VALUE-2' },
    { col1: reportNumber, col2: 'VALUE-3', col3: 'VALUE-4' },
    { col1: reportNumber, col2: 'VALUE-5', col3: 'VALUE-6' }
  ];
  const start = (pageIndex - 1) * pageSize;
  const rows = allRows.slice(start, start + pageSize);
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: {
      reportNumber,
      reportName: `Report ${reportNumber}`,
      columns,
      rows,
      pageIndex,
      pageSize,
      total: allRows.length
    }
  });
});

const reportDataExport = http.post(`${localUrl}/reportdataview/export`, () => {
  const csv = 'col1,col2\nvalue1,value2\n';
  return new HttpResponse(csv, {
    headers: {
      'Content-Type': 'application/vnd.ms-excel'
    }
  });
});

export const MockReportDataView = [reportDataInit, reportDataReports, reportDataQuery, reportDataExport];
