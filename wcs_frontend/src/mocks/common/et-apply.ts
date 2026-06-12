import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

// 获取提前结清试算数据
const getEtApplyTrial = http.get(`${localUrl}/prepayment/trial`, ({ request }) => {
  const url = new URL(request.url);
  const taskId = url.searchParams.get('taskId');
  const caseId = url.searchParams.get('caseId');
  const accountId = url.searchParams.get('accountId');

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "accountId": accountId || "117092",
      "caseId": caseId || "15821905939113346994",
      "waiveAmt": 0,
      "settlementAmount": 10000,
      "validList": [
        {
          "id": "Y",
          "value": "Y",
          "selected": ""
        },
        {
          "id": "N",
          "value": "N",
          "selected": ""
        }
      ],
      "taskId": taskId || "5c4063d996e94c7aa201ff3567541a7e",
      "customerName": "Customer MVL20"
    }
  });
});

// 执行提前结清试算
const calculateEtApply = http.post(`${localUrl}/prepayment/trial/result`, async ({ request }) => {
  const body = await request.json() as any;

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "accountId": body.accountId || "117092",
      "loanAccountNumber": body.loanAccountNumber || null,
      "caseId": body.caseId || "15821905939113346994",
      "clientDate": body.clientDate || "2026-01-26",
      "waiveAmt": body.waiveAmt || "1",
      "etChargePct": body.etChargePct || "1",
      "validList": [
        {
          "id": "Y",
          "value": "Y",
          "selected": body.waive === "Y"
        },
        {
          "id": "N",
          "value": "N",
          "selected": body.waive === "N"
        }
      ],
      "settlementAmount": 30775.22,
      "taskId": body.taskId || "5c4063d996e94c7aa201ff3567541a7e",
      "customerName": "Customer MVL20"
    }
  });
});

export const etApply = [
  getEtApplyTrial,
  calculateEtApply
];
