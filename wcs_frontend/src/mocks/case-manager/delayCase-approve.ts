import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getdelaycaseApprove = http.get(`${localUrl}/delaycase/delayCaseApproveList`, ({ request }) => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "create_time": "2024-06-15 14:30:00",
      "delay_date": "30",
      "procInst": {
        "procInstId": "DC20240615001",
        "applyMan": "李四 (Li Si)",
        "memo": "由于客户特殊情况，申请延长还款期限30天。",
        "status": "0"
      },
      "caseSumNewJoin": {
        "caseDeadEndDate": "2025-01-15"
      },
      "caseSumNew": {
        "overdueDD": "15"
      },
      "traceList": [
        {
          "nodeDefName": "Initial Review",
          "userNameCn": "Bob Smith",
          "handleTime": "2024-01-10 09:15:00",
          "comments": "Reviewed and forwarded for further processing."
        },
        {
          "nodeDefName": "Secondary Review",
          "userNameCn": "Carol White",
          "handleTime": "2024-01-12 11:30:00",
          "comments": "Approved for stage transfer."
        }
      ]
    },
    });
});

const submitApproval = http.post(`${localUrl}/delaycase/delaycaseApprove`, async ({ request }) => {
      return HttpResponse.json({
          "code": 200,
          "message": "OK",
          "data": "Success"
      });
  }
);

const submitReject = http.post(`${localUrl}/delaycase/delayCaseReject`, async ({ request }) => {
      return HttpResponse.json({
          "code": 200,
          "message": "OK",
          "data": "Success"
      });
  }
);


export const getdelaycaseApproveRequest = [
  getdelaycaseApprove,
  submitApproval,
  submitReject
];
