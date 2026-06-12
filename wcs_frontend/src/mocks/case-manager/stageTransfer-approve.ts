import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getStageTransferApprove = http.get(`${localUrl}/stagetransfer/stageTransferApproveList`, ({ request }) => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "stageApplication": {
        "currentStage": "FIELD_COLL",
        "targetStage": "INF_REPAIR"
      },
      "procInst": {
        "procInstId": "1234567890abcdef",
        "caseId": "16052512261417237989",
        "accountId": "ACTF6DF5802A0A72",
        "applyMan": "Alice Johnson",
        "memo": "Urgent case requiring immediate attention.",
        "status": "0"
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
    }
    });
});

const submitApproval = http.post(`${localUrl}/stageTransfer/stageTransferApprove`, async ({ request }) => {
      return HttpResponse.json({
          "code": 200,
          "message": "OK",
          "data": "Success"
      });
  }
);

const submitReject = http.post(`${localUrl}/stageTransfer/stageTransferReject`, async ({ request }) => {
      return HttpResponse.json({
          "code": 200,
          "message": "OK",
          "data": "Success"
      });
  }
);


export const getStageTransferApproveRequest = [
  getStageTransferApprove,
  submitApproval,
  submitReject
];
