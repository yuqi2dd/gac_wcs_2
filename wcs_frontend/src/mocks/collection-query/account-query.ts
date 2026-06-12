import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const accountQueryMockData = [
  {
    caseId: '16052512261426130260',
    accountId: 'ACTFEFD123C47E6F',
    customerName: 'Card customer 8',
    idNo: 'ID0001',
    overdueDate: '2026-01-01',
    overdueDays: 1,
    totalOdAmt: 31329.57,
    accountStatus: '20',
    inCollectionReason: '01',
    inCollectionDate: '2026-01-06',
    borrowedAmount: 100000.0,
    accountStatementCycleDate: '2026-01-05',
    odPrincipleAmount: 30000.0,
    overdueInterest: 1329.57,
    paymentDD: '5',
    financialProductNme: 'PL'
  },
  {
    caseId: '16052512261421779498',
    accountId: 'ACTFD59D0726A837',
    customerName: 'Card customer 12',
    idNo: 'ID0002',
    overdueDate: '2026-01-03',
    overdueDays: 3,
    totalOdAmt: 42743.0,
    accountStatus: '21',
    inCollectionReason: '00',
    inCollectionDate: '2026-01-08',
    borrowedAmount: 200000.0,
    accountStatementCycleDate: '2026-01-10',
    odPrincipleAmount: 40000.0,
    overdueInterest: 2743.0,
    paymentDD: '10',
    financialProductNme: 'AL'
  },
  {
    caseId: '15821905938814653632',
    accountId: '100354',
    customerName: 'Customer HSL2',
    idNo: 'ID0003',
    overdueDate: '2026-01-04',
    overdueDays: 5,
    totalOdAmt: 64325.18,
    accountStatus: '22',
    inCollectionReason: '01',
    inCollectionDate: '2026-01-09',
    borrowedAmount: 300000.0,
    accountStatementCycleDate: '2026-01-15',
    odPrincipleAmount: 60000.0,
    overdueInterest: 4325.18,
    paymentDD: '15',
    financialProductNme: 'CC'
  }
];

const getAccountQueryList = http.post(`${localUrl}/accountquery/doquery`, async ({ request }) => {
  const body = (await request.json()) as {
    pageIndex?: number;
    pageSize?: number;
    filters?: {
      accountId?: string;
      customerName?: string;
      paymentDD?: string;
      financialProductNme?: string;
    };
  };

  const pageIndex = body.pageIndex ?? 1;
  const pageSize = body.pageSize ?? 10;
  const filters = body.filters ?? {};

  let items = [...accountQueryMockData];

  if (filters.accountId) {
    items = items.filter(item => item.accountId.toLowerCase().includes(filters.accountId!.toLowerCase()));
  }
  if (filters.customerName) {
    items = items.filter(item => item.customerName.toLowerCase().includes(filters.customerName!.toLowerCase()));
  }
  if (filters.paymentDD) {
    items = items.filter(item => item.paymentDD === filters.paymentDD);
  }
  if (filters.financialProductNme) {
    items = items.filter(item => item.financialProductNme === filters.financialProductNme);
  }

  const total = items.length;
  const start = (pageIndex - 1) * pageSize;
  const end = start + pageSize;
  const pageItems = items.slice(start, end);

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      items: pageItems,
      total,
      page: pageIndex,
      size: pageSize,
      pages: Math.ceil(total / pageSize),
      first: pageIndex <= 1,
      last: end >= total
    }
  });
});

const getAccountQueryEnums = http.get(`${localUrl}/accountquery/enums`, ({ request }) => {
  const url = new URL(request.url);
  const type = url.searchParams.get('type');

  if (type === 'productType') {
    return HttpResponse.json({
      code: 200,
      message: 'OK',
      data: [
        { id: 'PL', value: 'Personal Loan' },
        { id: 'AL', value: 'Auto Loan' },
        { id: 'CC', value: 'Credit Card' }
      ]
    });
  }

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: []
  });
});

const exportAccountQueryCsv = http.post(`${localUrl}/accountquery/csv`, () => {
  const csv = [
    'Account No.,Customer Name,ID No.,Overdue Date,Overdue Days,Account Status,Collect Reason,Start Collect Date,Borrowed Amount,Account Statement Cycle Date,OD Principle Amount,Overdue interest,Total OD Amount',
    'ACTFEFD123C47E6F,Card customer 8,ID0001,2026-01-01,1,20,01,2026-01-06,100000.00,2026-01-05,30000.00,1329.57,31329.57',
    'ACTFD59D0726A837,Card customer 12,ID0002,2026-01-03,3,21,00,2026-01-08,200000.00,2026-01-10,40000.00,2743.00,42743.00'
  ].join('\n');

  return new HttpResponse(new Blob(['\uFEFF' + csv], { type: 'text/csv;charset=utf-8' }), {
    status: 200,
    headers: {
      'Content-Type': 'text/csv;charset=utf-8',
      'Content-Disposition': 'attachment; filename="account-query.csv"'
    }
  });
});

export const accountQuery = [getAccountQueryList, getAccountQueryEnums, exportAccountQueryCsv];
