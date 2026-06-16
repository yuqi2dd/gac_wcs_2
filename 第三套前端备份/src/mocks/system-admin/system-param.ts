import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

interface SystemParamItem {
  orgId: string;
  taskTypeId: string;
  paramName: string;
  paramValue?: string | null;
  paramDesc?: string | null;
  paramDescEn?: string | null;
  paramDescI18N?: string | null;
  isvalid?: string | null;
  updateDate?: string | null;
}

interface QueryRequest {
  pageIndex?: number;
  pageSize?: number;
  filters?: Partial<SystemParamItem>;
}

const orgForParam = [
  { value: 'ORG001', label: '总行催收中心' },
  { value: 'ORG002', label: '华南分中心' },
  { value: 'ORG003', label: '华东分中心' }
];

const taskTypeForParam = [
  { value: 'D1', label: '电催任务' },
  { value: 'V1', label: '外访任务' },
  { value: 'L1', label: '法催任务' }
];

const yesOrNo = [
  { value: 'Y', label: '是' },
  { value: 'N', label: '否' }
];

let systemParams: SystemParamItem[] = [
  {
    orgId: 'ORG001',
    taskTypeId: 'D1',
    paramName: 'MAX_DIAL_TIMES',
    paramValue: '6',
    paramDesc: '每日最大拨打次数',
    paramDescEn: 'Maximum dial times per day',
    paramDescI18N: '每日最大拨打次数',
    isvalid: 'Y',
    updateDate: '2026-02-20 10:30:00'
  },
  {
    orgId: 'ORG002',
    taskTypeId: 'V1',
    paramName: 'VISIT_RADIUS_KM',
    paramValue: '30',
    paramDesc: '外访半径（公里）',
    paramDescEn: 'Visit radius (km)',
    paramDescI18N: '外访半径（公里）',
    isvalid: 'Y',
    updateDate: '2026-02-21 09:12:00'
  },
  {
    orgId: 'ORG003',
    taskTypeId: 'L1',
    paramName: 'LEGAL_ESCALATE_DAYS',
    paramValue: '45',
    paramDesc: '法催升级天数',
    paramDescEn: 'Legal escalate days',
    paramDescI18N: '法催升级天数',
    isvalid: 'N',
    updateDate: '2026-02-22 14:45:00'
  }
];

function nowText(): string {
  const d = new Date();
  const pad = (n: number) => `${n}`.padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

function toI18N(item: Pick<SystemParamItem, 'paramDesc' | 'paramDescEn'>): string {
  return item.paramDesc || item.paramDescEn || '';
}

function contains(source: string | null | undefined, target: string | null | undefined): boolean {
  if (!target) {
    return true;
  }
  return (source || '').toLowerCase().includes(target.toLowerCase());
}

function sameKey(a: Pick<SystemParamItem, 'orgId' | 'taskTypeId' | 'paramName'>, b: Pick<SystemParamItem, 'orgId' | 'taskTypeId' | 'paramName'>): boolean {
  return a.orgId === b.orgId && a.taskTypeId === b.taskTypeId && a.paramName === b.paramName;
}

const query = http.post(`${localUrl}/system-param/query`, async ({ request }) => {
  const body = (await request.json().catch(() => ({}))) as QueryRequest;
  const pageIndex = Math.max(1, Number(body.pageIndex) || 1);
  const pageSize = Math.max(1, Number(body.pageSize) || 10);
  const filters = body.filters || {};

  const filtered = systemParams.filter(item => {
    return (
      contains(item.orgId, filters.orgId) &&
      contains(item.taskTypeId, filters.taskTypeId) &&
      contains(item.paramName, filters.paramName) &&
      contains(item.paramValue || '', filters.paramValue) &&
      (!filters.isvalid || item.isvalid === filters.isvalid)
    );
  });

  const start = (pageIndex - 1) * pageSize;
  const list = filtered.slice(start, start + pageSize);

  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: {
      pageIndex,
      pageSize,
      total: filtered.length,
      pages: Math.ceil(filtered.length / pageSize),
      list
    }
  });
});

const detail = http.get(`${localUrl}/system-param/detail/:orgId/:taskTypeId/:paramName`, ({ params }) => {
  const orgId = String(params['orgId'] || '');
  const taskTypeId = String(params['taskTypeId'] || '');
  const paramName = String(params['paramName'] || '');

  const found = systemParams.find(item => sameKey(item, { orgId, taskTypeId, paramName }));

  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: found || null
  });
});

const create = http.post(`${localUrl}/system-param/create`, async ({ request }) => {
  const body = (await request.json().catch(() => ({}))) as SystemParamItem;
  const item: SystemParamItem = {
    orgId: body.orgId,
    taskTypeId: body.taskTypeId,
    paramName: body.paramName,
    paramValue: body.paramValue || '',
    paramDesc: body.paramDesc || '',
    paramDescEn: body.paramDescEn || '',
    paramDescI18N: toI18N(body),
    isvalid: body.isvalid || 'Y',
    updateDate: nowText()
  };

  const existedIndex = systemParams.findIndex(row => sameKey(row, item));
  if (existedIndex >= 0) {
    systemParams[existedIndex] = item;
  } else {
    systemParams = [item, ...systemParams];
  }

  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const update = http.put(`${localUrl}/system-param/update/:orgId/:taskTypeId/:paramName`, async ({ params, request }) => {
  const orgId = String(params['orgId'] || '');
  const taskTypeId = String(params['taskTypeId'] || '');
  const paramName = String(params['paramName'] || '');
  const body = (await request.json().catch(() => ({}))) as Partial<SystemParamItem>;

  const index = systemParams.findIndex(item => sameKey(item, { orgId, taskTypeId, paramName }));
  if (index >= 0) {
    const merged: SystemParamItem = {
      ...systemParams[index],
      ...body,
      orgId,
      taskTypeId,
      paramName,
      paramDescI18N: toI18N({
        paramDesc: body.paramDesc ?? systemParams[index].paramDesc,
        paramDescEn: body.paramDescEn ?? systemParams[index].paramDescEn
      }),
      updateDate: nowText()
    };
    systemParams[index] = merged;
  }

  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const remove = http.delete(`${localUrl}/system-param/delete/:orgId/:taskTypeId/:paramName`, ({ params }) => {
  const orgId = String(params['orgId'] || '');
  const taskTypeId = String(params['taskTypeId'] || '');
  const paramName = String(params['paramName'] || '');

  systemParams = systemParams.filter(item => !sameKey(item, { orgId, taskTypeId, paramName }));

  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const options = http.get(`${localUrl}/system-param/options`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: {
      orgForParam,
      taskTypeForParam,
      yesOrNo
    }
  });
});

export const systemParam = [query, detail, create, update, remove, options];
