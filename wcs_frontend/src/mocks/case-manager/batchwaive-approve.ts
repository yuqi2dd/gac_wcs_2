import { batchwaiveApproveData } from '@app/pages/case-manager/case-approve/batchwaive-approve/batchwaive-approve.service';
import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getbatchwaiveApproveList = http.get(`${localUrl}/batchwaive/batchwaiveApprove`, ({ request }) => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "accountId": "ACCT2023060001",
      "customerName": "某大型企业客户",
      "waiverlist": [
        {
          "waiveType": "1",
          "amtWhenWaive": "5000.00",
          "waivePercent": "50",
          "waiveAmt": "2500.00"
        },
        {
          "waiveType": "7",
          "amtWhenWaive": "1200.00",
          "waivePercent": "100",
          "waiveAmt": "1200.00"
        }
      ],
      "totalWaiveAmt": 3700.00,
      "waiveReason": "客户为长期战略合作伙伴，受市场环境影响，申请本次批量费用减免以维持合作关系。",
      "overMaxWaiveAmt": "N",
      "procInstId": {
        "status": "0"
      },
      "traceList": [
        {
          "nodeDefName": "发起申请",
          "userNameCn": "张三 (销售代表)",
          "handleTime": "2024-05-20 09:30:15",
          "comments": "已与客户确认减免细节，提交申请。"
        },
        {
          "nodeDefName": "区域经理审批",
          "userNameCn": "李四 (区域经理)",
          "handleTime": "2024-05-21 11:05:00",
          "comments": "情况属实，同意。转交总部审批。"
        }
      ],
      "lastApprove": [
        {
          "userId": "director_wang",
          "userNameI18N": "王总监 (Director Wang)"
        },
        {
          "userId": "cfo_chen",
          "userNameI18N": "陈首席财务官 (CFO Chen)"
        }
      ],
      "type": "BatchWaive",
      "approveStage": "2"
    } as batchwaiveApproveData 
  });
}
);

/**
* 模拟 POST /batchwaive/batchwaiveapproveFinish
*/
const submitApproval = http.post(`${localUrl}/batchwaive/batchwaiveapproveFinish`, async ({ request }) => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "accountId": "ACC-2024-0521-001",
      "customerName": "某大型企业客户",
      "totalWaiveAmt": 3700.00,
      "waiveReason": "客户为长期战略合作伙伴，受市场环境影响，申请本次批量费用减免以维持合作关系。",
      "isApprove": "0", 
      "waiverlist": [
        {
          "waiveType": "1",
          "amtWhenWaive": 5000.00,
          "waivePercent": 50,
          "waiveAmt": 2500.00,
          "isSyn": "Y",
          "synMsg": "同步成功"
        },
        {
          "waiveType": "7",
          "amtWhenWaive": 1200.00,
          "waivePercent": 100,
          "waiveAmt": 1200.00,
          "isSyn": "N",
          "synMsg": "同步失败: 目标系统接口超时"
        }
      ]
    }
  });
}
);

/**
* 模拟 POST /batchwaive/batchwaiveReject
*/
const submitReject = http.post(`${localUrl}/batchwaive/batchwaiveReject`, async ({ request }) => {
  return HttpResponse.json({
      "code": 200,
      "message": "OK",
      "data": "Success"
  });
}
);


/**
* 模拟 GET /batchwaive/batchwaiveHistory
*/
const getWaiverHistory = http.get(`${localUrl}/batchwaive/batchwaiveHistory`, ({ request }) => {
return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": [
      {
        "record2": {
          "waiveType": "费用",
          "waiveAmt": 150.00,
          "waivePercent": 100,
          "proposer": "李四",
          "createDt": "2023-11-20 14:00:00",
          "waiveRental": "",
          "chargeCode": "LATE_FEE_2023",
          "isApprove": "1",
          "isSyn": "Y",
          "synMsg": "同步成功"
        }
      },
      {
        "record2": {
          "waiveType": "套餐本金",
          "waiveAmt": 2000.00,
          "waivePercent": 20,
          "proposer": "李四",
          "createDt": "2023-09-05 18:30:00",
          "waiveRental": "",
          "chargeCode": "PKG_PRINCIPAL_01",
          "isApprove": "2",
          "isSyn": "Y",
          "synMsg": ""
        }
      }
    ] 
  });
}
);

export const getbatchwaiveApproveListRequest =  [
  getbatchwaiveApproveList,
  submitApproval,
  submitReject,
  getWaiverHistory
];