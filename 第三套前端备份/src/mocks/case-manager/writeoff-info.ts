import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getWriteoffInfo = http.get(`${localUrl}/writeoff/view`, ({ request })=> {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "caseId": "16052512261417237989",
      "writeoffs": {
        "writeoffId": "402848ff7a6140a2017a6140eec70008",
        "caseId": "16052512261417237989",
        "accountId": "ACTF6DF5802A0A72",
        "accountNo": "ACTF6DF5802A0A72",
        "customername": "Card customer 16",
        "writeOffFlag": "Y",
        "cmswriteoffdate": null,
        "ncaWriteoffFlag": "N",
        "remark": "...",
        "cmsremark": null,
        "updatetime": null,
        "userid": null,
        "cmsPackagePrincipal": 1000,
        "cmsPackageInterest": 100,
        "cmsPackageCharge": 10,
        "packagePrincipal": 800,
        "packageInterest": 80,
        "packageCharge": 8,
        "wcsInterest": 5,
        "wcsCharge": 2,
        "status": "4",
        "applyDate": "2021-06-28T08:48:03.000+00:00",
        "checkTime": null,
        "checkMan": null,
        "applyPricipal": 1000,
        "applyInterest": 100,
        "applyPenalty": 50,
        "applyCharge": 10,
        "approvedDate": "2021-07-01T10:00:00.000+00:00",
        "parkingFee": null,
        "rejectReason": null,
        "ncaWriteoffDate": "2021-09-01T07:10:12.000+00:00"
      },
      "repayList": [
        {
          "entryId": "entry_001",
          "repaymentAmt": 500.00,
          "repaymentPnme": "张三",
          "entryTime": "2022-01-10T14:30:00.000+00:00",
          "userId": "user_A",
          "entryFlag": "Y"
        },
        {
          "entryId": "entry_002",
          "repaymentAmt": 200.00,
          "repaymentPnme": "李四",
          "entryTime": "2022-02-15T11:00:00.000+00:00",
          "userId": "user_B",
          "entryFlag": "P"
        },
        {
          "entryId": "entry_003",
          "repaymentAmt": 300.00,
          "repaymentPnme": "王五",
          "entryTime": "2022-03-20T09:00:00.000+00:00",
          "userId": "user_C",
          "entryFlag": "Y"
        }
      ],
      "writeoffsHisMap": {
        "entry_001": {
          "gobackUser": "auditor_chen",
          "gobackTime": "2022-01-11T10:20:30.000+00:00",
          "status": "Returned"
        },
        "entry_002": "N"
      }
    }
  });
});


export const getWriteoffInfoRequest = [getWriteoffInfo];