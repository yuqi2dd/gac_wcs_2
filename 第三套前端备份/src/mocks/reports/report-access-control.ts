import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const reportAccessControlQuery = http.post(`${localUrl}/rolereport/query`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: {
      list: [
        {
          roleReportId: 1,
          roleId: 'ROLE001',
          roleName: 'GBSG admin',
          reportCategoryId: '1001',
          reportCategoryName: 'Card Groups',
          reportTypeId: '1001',
          reportTypeName: 'TEST Report',
          reportNumber: 'RPT00001',
          reportName: 'TEST Report'
        }
      ],
      pageIndex: 1,
      pageSize: 10,
      pages: 1,
      total: 1
    }
  });
});

const reportAccessControlPreAdd = http.post(`${localUrl}/rolereport/preAdd`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: {
      roleList: [{ value: 'ROLE001', label: 'GBSG admin' }],
      reportCategoryList: [{ value: '1001', label: 'Card Groups' }],
      reportTypeList: [{ value: '1001', label: 'TEST Report' }],
      reportList: [{ value: 'RPT00001', label: 'TEST Report' }]
    }
  });
});

const reportAccessControlDetail = http.get(`${localUrl}/rolereport/detail/:id`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: {
      roleReport: {
        roleReportId: 1,
        roleId: 'ROLE001',
        reportCategoryId: '1001',
        reportTypeId: '1001',
        reportNumber: 'RPT00001'
      },
      roleList: [{ value: 'ROLE001', label: 'GBSG admin' }],
      reportCategoryList: [{ value: '1001', label: 'Card Groups' }],
      reportTypeList: [{ value: '1001', label: 'TEST Report' }],
      reportList: [{ value: 'RPT00001', label: 'TEST Report' }]
    }
  });
});

const reportAccessControlAdd = http.post(`${localUrl}/rolereport/add`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const reportAccessControlUpdate = http.post(`${localUrl}/rolereport/update`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const reportAccessControlDelete = http.delete(`${localUrl}/rolereport/delete/:id`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

export const MockReportAcessControl = [
  reportAccessControlQuery,
  reportAccessControlPreAdd,
  reportAccessControlDetail,
  reportAccessControlAdd,
  reportAccessControlUpdate,
  reportAccessControlDelete
];
