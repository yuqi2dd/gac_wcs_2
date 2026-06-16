import { localUrl } from '@env/environment';

import { http, HttpResponse } from 'msw';

type ReportDefineItem = {
	reportNumber: string;
	reportCategoryId: string;
	reportCategoryName: string;
	reportTypeId: string;
	reportTypeName: string;
	reportName: string;
	reportPeriod: string;
	sqlKey: string;
	rpSqlContent: string;
	isSuccess: number;
};

const reportCategoryList = [
	{ reportTypeId: 'RSST', reportTypeName: 'Default Report' },
	{ reportTypeId: 'CGBS', reportTypeName: 'Car Group' }
];

const reportTypeList = [
	{ reportTypeId: '1000', reportTypeName: 'Collector Ranking Report', reportCategoryId: 'RSST' },
	{ reportTypeId: '1001', reportTypeName: 'Repayment Ratio Report', reportCategoryId: 'RSST' },
	{ reportTypeId: '1002', reportTypeName: 'Outsource Report', reportCategoryId: 'CGBS' },
	{ reportTypeId: '1010', reportTypeName: 'Collection Result Report', reportCategoryId: 'CGBS' }
];

const mockReportDefines: ReportDefineItem[] = [
	{
		reportNumber: '40000000',
		reportCategoryId: 'RSST',
		reportCategoryName: 'Default Report',
		reportTypeId: '1000',
		reportTypeName: 'TEST Report',
		reportName: 'TEST Report',
		reportPeriod: 'daily',
		sqlKey: 'RPT40000000',
		rpSqlContent: 'select * from t where dt >= <param>beginDate and dt <= <param>endDate',
		isSuccess: 1
	},
	{
		reportNumber: '30001000',
		reportCategoryId: 'CGBS',
		reportCategoryName: 'Car Group',
		reportTypeId: '1002',
		reportTypeName: 'Outsource Report',
		reportName: 'Outsource Commission Report',
		reportPeriod: 'monthly',
		sqlKey: 'RPT30001000',
		rpSqlContent: 'select * from outsource_comm where biz_date >= <param>beginDate and biz_date <= <param>endDate',
		isSuccess: 1
	},
	{
		reportNumber: '20210728',
		reportCategoryId: 'RSST',
		reportCategoryName: 'Default Report',
		reportTypeId: '1000',
		reportTypeName: 'Collector Ranking Report',
		reportName: 'Collection Task Detail Report',
		reportPeriod: 'weekly',
		sqlKey: 'RPT20210728',
		rpSqlContent: 'select * from collect_task where org = <param>collectionOrg and d >= <param>beginDate and d <= <param>endDate',
		isSuccess: 1
	},
	{
		reportNumber: '20240101',
		reportCategoryId: 'RSST',
		reportCategoryName: 'Default Report',
		reportTypeId: '1001',
		reportTypeName: 'Repayment Ratio Report',
		reportName: 'Repayment Ratio Summary',
		reportPeriod: 'monthly',
		sqlKey: 'RPT20240101',
		rpSqlContent: 'select * from repay_ratio where d >= <param>beginDate and d <= <param>endDate',
		isSuccess: 0
	}
];

const reportDefineQuery = http.post(`${localUrl}/reportdefine/query`, async ({ request }) => {
	const body = (await request.json()) as {
		pageIndex?: number;
		pageSize?: number;
		filters?: { reportNumber?: string; reportName?: string; reportCategoryId?: string; reportTypeId?: string };
	};

	const pageIndex = body.pageIndex && body.pageIndex > 0 ? body.pageIndex : 1;
	const pageSize = body.pageSize && body.pageSize > 0 ? body.pageSize : 10;

	const reportNumber = body.filters?.reportNumber?.trim().toLowerCase() ?? '';
	const reportName = body.filters?.reportName?.trim().toLowerCase() ?? '';
	const reportCategoryId = body.filters?.reportCategoryId?.trim().toLowerCase() ?? '';
	const reportTypeId = body.filters?.reportTypeId?.trim().toLowerCase() ?? '';

	const filtered = mockReportDefines.filter(item => {
		const hitNumber = !reportNumber || item.reportNumber.toLowerCase().includes(reportNumber);
		const hitName = !reportName || item.reportName.toLowerCase().includes(reportName);
		const hitCategory = !reportCategoryId || item.reportCategoryId.toLowerCase().includes(reportCategoryId);
		const hitType = !reportTypeId || item.reportTypeId.toLowerCase().includes(reportTypeId);
		return hitNumber && hitName && hitCategory && hitType;
	});

	const start = (pageIndex - 1) * pageSize;
	const list = filtered.slice(start, start + pageSize);

	return HttpResponse.json({
		code: 200,
		message: 'SUCCESS',
		data: {
			list,
			pageIndex,
			pageSize,
			pages: Math.ceil(filtered.length / pageSize),
			total: filtered.length
		}
	});
});

const reportDefinePreAdd = http.post(`${localUrl}/reportdefine/preAdd`, () => {
	return HttpResponse.json({
		code: 200,
		message: 'SUCCESS',
		data: {
			reportDefine: null,
			reportCategoryList,
			reportTypeList
		}
	});
});

const reportDefineDetail = http.get(`${localUrl}/reportdefine/detail/:reportNumber`, ({ params }) => {
	const reportNumber = String(params['reportNumber'] ?? '');
	const found = mockReportDefines.find(item => item.reportNumber === reportNumber) ?? mockReportDefines[0];

	return HttpResponse.json({
		code: 200,
		message: 'SUCCESS',
		data: {
			reportDefine: found,
			reportCategoryList,
			reportTypeList
		}
	});
});

const reportDefineAdd = http.post(`${localUrl}/reportdefine/add`, () => {
	return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const reportDefineUpdate = http.post(`${localUrl}/reportdefine/update`, () => {
	return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const reportDefineDelete = http.delete(`${localUrl}/reportdefine/delete/:reportNumber`, () => {
	return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

export const MockReportDefine = [
	reportDefineQuery,
	reportDefinePreAdd,
	reportDefineDetail,
	reportDefineAdd,
	reportDefineUpdate,
	reportDefineDelete
];
