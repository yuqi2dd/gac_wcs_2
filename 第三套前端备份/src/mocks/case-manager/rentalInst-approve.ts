import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getrentalInstApproveList = http.get(`${localUrl}/rentalInst/rentalInstApproveList`, ({ request }) => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {"isCheck": "Y",
    "overMaxWaiveAmt": "N",
    "accountId":"ACCT2023060001",
    "customerName":"张三",

    "rentalInterest": {
      "RENTAL_ID":"RENTAL2023060001",
      "INTEREST_AMT": 1500
    },

    "waiveOff": {
      "procInstId":"PROC2023060001",
      "id":"WAIVE2023060001",
      "approveStage":"1",
      "waivePercent":50,
      "waiveReason":"客户经济困难"
    },

    "lastApprove": [
      {
        "userId": "manager_wang",
        "userNameI18N": "王经理 (Manager Wang)"
      },
      {
        "userId": "director_li",
        "userNameI18N": "李总监 (Director Li)"
      }
    ],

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
    ],

    "procInst": {
      "status":"0"
    }
  }
  });
});

const submitApproval = http.post(`${localUrl}/rentalInst/rentalInstApprove`, async ({ request }) => {
      return HttpResponse.json({
          "code": 200,
          "message": "OK",
          "data": "Success"
      });
  }
);

const submitReject = http.post(`${localUrl}/rentalInst/rentalInstReject`, async ({ request }) => {
      return HttpResponse.json({
          "code": 200,
          "message": "OK",
          "data": "Success"
      });
  }
);


export const getrentalInstApproveListRequest = [
  getrentalInstApproveList,
  submitApproval,
  submitReject
];
