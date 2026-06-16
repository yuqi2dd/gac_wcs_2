import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getWaiveOffApproveFinish = http.get(`${localUrl}/waiveoff/approveFinish`, ({ request })=> {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "waivePercent": "30",
      "waiveAmt": "7350.00",
      "waiveReason": "客户因疫情影响，收入锐减，表达了强烈的还款意愿但能力有限，申请部分本金减免以尽快结清。",
      "isApprove": "1"
    }
    });
});


const submitReject = http.post(`${localUrl}/waiveoff/approveReject/`, async ({ request }) => {
    return HttpResponse.json({
        "code": 200,
        "message": "OK",
        "data": "Success"
    });
  }
  );


export const getWaiveOffApproveFinishRequest = [
  getWaiveOffApproveFinish,
  submitReject
];