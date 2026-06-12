import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

// GET: /wcs/clicktocall/check-compliance - 合规检查
const checkCompliance = http.get(`${localUrl}/wcs/clicktocall/check-compliance`, ({ request }) => {
  const url = new URL(request.url);
  const caseId = url.searchParams.get('caseId');
  const destination = url.searchParams.get('destination');

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      allowed: true,
      reason: null
    }
  });
});

// POST: /wcs/clicktocall/dial - 拨打电话
const dial = http.post(`${localUrl}/wcs/clicktocall/dial`, async ({ request }) => {
  const body = await request.json() as { caseId: string; destination: string };

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      refId: `REF-${Date.now()}`,
      status: 'SUCCESS',
      message: 'Call initiated successfully'
    }
  });
});

// POST: /wcs/clicktocall/manual-dial - 手动拨号
const manualDial = http.post(`${localUrl}/wcs/clicktocall/manual-dial`, async ({ request }) => {
  const body = await request.json() as { caseId: string; destination: string };

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      refId: `MREF-${Date.now()}`,
      status: 'SUCCESS',
      message: 'Manual call initiated successfully'
    }
  });
});

// POST: /wcs/clicktocall/upload-result - 电话系统回传（前端无需主动调用，仅提供 mock）
const uploadResult = http.post(`${localUrl}/wcs/clicktocall/upload-result`, async ({ request }) => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: null
  });
});

// GET: /wcs/clicktocall/records/{caseId} - 获取通话记录
const getRecords = http.get(`${localUrl}/wcs/clicktocall/records/:caseId`, ({ params }) => {
  const { caseId } = params;

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: [
      {
        id: 1,
        refId: 'REF-1001',
        uniqueId: 'UID-20260101-001',
        caseId: caseId,
        agentId: 'agent001',
        agentName: 'Alice Wong',
        source: '8621-12345678',
        destination: '13800138001',
        isManualDial: false,
        dialBegin: '2026-03-20 09:15:00',
        dialEnd: '2026-03-20 09:15:05',
        hangupTime: '2026-03-20 09:17:30',
        waitingTime: 5,
        conversationTime: 145,
        callStatus: 'ANSWERED',
        callResult: 'PROMISE_TO_PAY',
        cause: null,
        recordingUrl: 'http://storage.example.com/recordings/20260320_091500.mp3',
        createdAt: '2026-03-20 09:15:00'
      },
      {
        id: 2,
        refId: 'REF-1002',
        uniqueId: null,
        caseId: caseId,
        agentId: 'agent001',
        agentName: 'Alice Wong',
        source: '8621-12345678',
        destination: '13900139002',
        isManualDial: true,
        dialBegin: '2026-03-19 14:30:00',
        dialEnd: null,
        hangupTime: null,
        waitingTime: null,
        conversationTime: null,
        callStatus: 'NO_ANSWER',
        callResult: null,
        cause: 'No answer after 30s',
        recordingUrl: null,
        createdAt: '2026-03-19 14:30:00'
      },
      {
        id: 3,
        refId: 'REF-1003',
        uniqueId: 'UID-20260318-003',
        caseId: caseId,
        agentId: 'agent002',
        agentName: 'Bob Chen',
        source: '8621-12345678',
        destination: '13700137003',
        isManualDial: false,
        dialBegin: '2026-03-18 10:00:00',
        dialEnd: '2026-03-18 10:00:08',
        hangupTime: '2026-03-18 10:03:45',
        waitingTime: 8,
        conversationTime: 217,
        callStatus: 'ANSWERED',
        callResult: 'REFUSED_TO_PAY',
        cause: null,
        recordingUrl: 'http://storage.example.com/recordings/20260318_100000.mp3',
        createdAt: '2026-03-18 10:00:00'
      },
      {
        id: 4,
        refId: 'REF-1004',
        uniqueId: 'UID-20260325-004',
        caseId: caseId,
        agentId: 'agent001',
        agentName: 'Alice Wong',
        source: '8621-12345678',
        destination: '13600136004',
        isManualDial: false,
        dialBegin: '2026-03-25 11:20:00',
        dialEnd: '2026-03-25 11:20:06',
        hangupTime: '2026-03-25 11:25:18',
        waitingTime: 6,
        conversationTime: 312,
        callStatus: 'ANSWERED',
        callResult: 'PROMISE_TO_PAY',
        cause: null,
        recordingUrl: 'http://storage.example.com/recordings/20260325_112000.mp3',
        createdAt: '2026-03-25 11:20:00'
      }
    ]
  });
});

export const clickToCall = [checkCompliance, dial, manualDial, uploadResult, getRecords];
