import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const gettransmitcaseApprove = http.get(`${localUrl}/transmitcase/transmitcaseApproveList`, ({ request }) => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "procInstId":{
        "procInstId": "abcdef1234567890",
        "status": "0"
      },
      "map": {
        "apply_man": "John Doe",
        "case_num": "CASE20240601001",
        "position_name": "Senior Case Manager",
        "case_ids": "1001,1002,1003",
        "case_end_date": "2024-12-31",
        "total_amt": "15000.00",
        "avg_overday": "45",
        "memo": "Requesting case transfer due to workload balancing."
      } 
    }
    });
});

const submitApproval = http.post(`${localUrl}/transmitcase/transmitcaseApprove/`, async ({ request }) => {
      return HttpResponse.json({
          "code": 200,
          "message": "OK",
          "data": "Success"
      });
  }
);

const submitReject = http.post(`${localUrl}/transmitcase/transmitcaseReject/`, async ({ request }) => {
      return HttpResponse.json({
          "code": 200,
          "message": "OK",
          "data": "Success"
      });
  }
);


export const gettransmitcaseApproveRequest = [
  gettransmitcaseApprove,
  submitApproval,
  submitReject
];
