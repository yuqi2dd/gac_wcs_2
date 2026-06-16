import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

// GET: /outbound - 获取外访记录预览数据
const getFieldVisitPreview = http.get(`${localUrl}/outbound`, ({ request }) => {
  const url = new URL(request.url);
  const caseId = url.searchParams.get('caseId');
  const taskId = url.searchParams.get('taskId');

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "totalOdAmt": 32116.38000,
      "caseDuePhase": "RAMG OD 1-30 Bucket",
      "overdueDD": 899,
      "customerName": "张武",
      "collector": "zhangaa"
    }
  });
});

// POST: /outbound/save - 保存外访记录
const saveFieldVisit = http.post(`${localUrl}/outbound/save`, async ({ request }) => {
  const body = await request.json() as any;

  // 验证必填字段
  if (!body.caseId || !body.addressType || !body.visitAddress || !body.visitObj ||
      !body.visitorOne || !body.visitStartTime || !body.visitEndTime || !body.visitorResult) {
    return HttpResponse.json({
      "code": 400,
      "message": "Required fields are missing",
      "data": null
    }, { status: 400 });
  }

  // 验证时间范围
  const startTime = new Date(body.visitStartTime).getTime();
  const endTime = new Date(body.visitEndTime).getTime();

  if (startTime > endTime) {
    return HttpResponse.json({
      "code": 400,
      "message": "Visit start time cannot be later than end time",
      "data": null
    }, { status: 400 });
  }

  return HttpResponse.json({
    "code": 200,
    "message": "Field visit record saved successfully",
    "data": {
      "success": true,
      "id": "FV" + Date.now()
    }
  });
});

export const fieldVisitLog = [getFieldVisitPreview, saveFieldVisit];
