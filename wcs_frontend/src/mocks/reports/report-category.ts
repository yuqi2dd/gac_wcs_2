import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const reportCategory = http.post(`${localUrl}/reportcategory/query`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data:
    {
list: [
    {
      reportCategoryId: 'RSST',
      reportCategoryName: 'Default Report',
    },
    {
      reportCategoryId: 'CGBS',
      reportCategoryName: 'Car Group',
    },
    {
      reportCategoryId: 'SLSM',
      ReportCategoryName: 'Sales Summary',
    },
    {
      reportCategoryId: 'USAC',
      reportCategoryName: 'User Activity',
    },
    {
      reportCategoryId: 'IVST',
      reportCategoryName: 'Inventory Status',
    },
    {
      reportCategoryId: 'FNPR',
      reportCategoryName: 'Financial Performance',
    },
    {
      reportCategoryId: 'RGSL',
      reportCategoryName: 'Regional Sales',
    },
    {
      reportCategoryId: 'SYAL',
      reportCategoryName: 'System Audit Log',
    },
    {
      reportCategoryId: 'CSFB',
      reportCategoryName: 'Customer Feedback',
    },
    {
      reportCategoryId: 'MKCP',
      reportCategoryName: 'Marketing Campaign',
    },
  ],
    pageIndex: 1,
    pageSize: 10,
    pages: 3,
    total: 24
    }

  });
});
const preAddReportCategory = http.post(`${localUrl}/reportcategory/preAdd`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data:{}})
});

const detailReportCategory = http.get(`${localUrl}/reportcategory/detail/RSST`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: {
    reportCategory: {
      reportCategoryId: 'RSST',
      reportCategoryName: 'Default Report'
    }
  } });
});

export const MockReportCategory = [reportCategory, preAddReportCategory, detailReportCategory];
