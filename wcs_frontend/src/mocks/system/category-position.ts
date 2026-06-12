import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

interface TaskCategory {
  taskCategoryId: string;
  taskCategoryNameCn: string;
  taskCategoryNameEn: string;
}

interface Mapping {
  taskCategoryId: string;
  taskCategoryName: string;
  positionId: string;
  positionName: string;
  power: number;
}

const categories: TaskCategory[] = [
  { taskCategoryId: 'D1', taskCategoryNameCn: '电催队列', taskCategoryNameEn: 'Dialer Queue' },
  { taskCategoryId: 'V1', taskCategoryNameCn: '外访队列', taskCategoryNameEn: 'Visit Queue' },
  { taskCategoryId: 'L1', taskCategoryNameCn: '法催队列', taskCategoryNameEn: 'Legal Queue' }
];

const allPositions = [
  { positionId: 'POS001', positionName: '催收一组' },
  { positionId: 'POS002', positionName: '催收二组' },
  { positionId: 'POS003', positionName: '外访组' },
  { positionId: 'POS004', positionName: '法催组' }
];

let mappings: Mapping[] = [
  { taskCategoryId: 'D1', taskCategoryName: '电催队列', positionId: 'POS001', positionName: '催收一组', power: 10 },
  { taskCategoryId: 'D1', taskCategoryName: '电催队列', positionId: 'POS002', positionName: '催收二组', power: 20 },
  { taskCategoryId: 'V1', taskCategoryName: '外访队列', positionId: 'POS003', positionName: '外访组', power: 30 }
];

const queryCategories = http.get(`${localUrl}/category-position/categories`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: categories });
});

const queryByCategory = http.get(`${localUrl}/category-position/list`, ({ request }) => {
  const url = new URL(request.url);
  const taskCategoryId = url.searchParams.get('taskCategoryId') || '';
  const list = mappings.filter(item => item.taskCategoryId === taskCategoryId);
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: list });
});

const preAdd = http.get(`${localUrl}/category-position/pre-add`, ({ request }) => {
  const url = new URL(request.url);
  const taskCategoryId = url.searchParams.get('taskCategoryId') || '';
  const selectedCategory = categories.find(c => c.taskCategoryId === taskCategoryId);
  const exists = new Set(mappings.filter(item => item.taskCategoryId === taskCategoryId).map(item => item.positionId));
  const candidates = allPositions.filter(item => !exists.has(item.positionId));

  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: {
      taskCategoryId,
      taskCategoryName: selectedCategory?.taskCategoryNameCn || taskCategoryId,
      candidates
    }
  });
});

const create = http.post(`${localUrl}/category-position/create`, async ({ request }) => {
  const body = (await request.json()) as { taskCategoryId: string; positionId: string; power: number };
  if (mappings.some(item => item.taskCategoryId === body.taskCategoryId && item.positionId === body.positionId)) {
    return HttpResponse.json({ code: 400, message: 'Mapping already exists', data: null });
  }

  const category = categories.find(c => c.taskCategoryId === body.taskCategoryId);
  const position = allPositions.find(p => p.positionId === body.positionId);
  mappings.unshift({
    taskCategoryId: body.taskCategoryId,
    taskCategoryName: category?.taskCategoryNameCn || body.taskCategoryId,
    positionId: body.positionId,
    positionName: position?.positionName || body.positionId,
    power: body.power
  });

  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const detail = http.get(`${localUrl}/category-position/detail/:taskCategoryId/:positionId`, ({ params }) => {
  const taskCategoryId = String(params['taskCategoryId'] || '');
  const positionId = String(params['positionId'] || '');
  const found = mappings.find(item => item.taskCategoryId === taskCategoryId && item.positionId === positionId) || null;
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: found });
});

const update = http.put(`${localUrl}/category-position/update/:taskCategoryId/:positionId`, async ({ params, request }) => {
  const taskCategoryId = String(params['taskCategoryId'] || '');
  const positionId = String(params['positionId'] || '');
  const body = (await request.json()) as { power: number };

  mappings = mappings.map(item => {
    if (item.taskCategoryId === taskCategoryId && item.positionId === positionId) {
      return { ...item, power: body.power };
    }
    return item;
  });

  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const remove = http.delete(`${localUrl}/category-position/delete/:taskCategoryId/:positionId`, ({ params }) => {
  const taskCategoryId = String(params['taskCategoryId'] || '');
  const positionId = String(params['positionId'] || '');
  mappings = mappings.filter(item => !(item.taskCategoryId === taskCategoryId && item.positionId === positionId));
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

export const categoryPosition = [queryCategories, queryByCategory, preAdd, create, detail, update, remove];
