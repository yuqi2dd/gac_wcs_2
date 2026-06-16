import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

// 获取案件标识信息
const getCaseTagView = http.get(`${localUrl}/flag/view`, ({ request }) => {
  const url = new URL(request.url);
  const caseId = url.searchParams.get('caseId');
  const taskId = url.searchParams.get('taskId');

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
        "lostContactFlag": "N",
        "OverduecauseCode": [
            {
                "id": "00001",
                "value": "No repayment capability"
            },
            {
                "id": "00002",
                "value": "Not willing to repay"
            },
            {
                "id": "00005",
                "value": "Dispute"
            },
            {
                "id": "00006",
                "value": "Fraud"
            },
            {
                "id": "00007",
                "value": "Other"
            }
        ],
        "CaseFlag": {
            "seqId": "402848ff7a616035017a616085dd002a",
            "caseId": "15821905938869616158",
            "homeAddr1FlagOn": "N",
            "homeAddr1Flag": null,
            "homeAddr2FlagOn": "N",
            "homeAddr2Flag": null,
            "homeAddr3FlagOn": "N",
            "homeAddr3Flag": null,
            "workAddr1FlagOn": "N",
            "workAddr1Flag": null,
            "workAddr2FlagOn": "N",
            "workAddr2Flag": null,
            "workAddr3FlagOn": "N",
            "workAddr3Flag": null,
            "strawBuyerOn": "N",
            "strawBuyer": null,
            "fieldFlagOn": "N",
            "fieldFlag": null,
            "vehicleFlagOn": "N",
            "vehicleFlag": null,
            "gpsFlag": "N",
            "permanent1FlagOn": "N",
            "permanent1Flag": null,
            "liabilityFlagOn": "N",
            "liabilityFlag": null,
            "overdueFlagOn": "N",
            "overdueFlag": null,
            "whiteListOn": "Y",
            "whiteList": "N",
            "dynamicCustGroup": null,
            "isOffenOverdue": null
        },
        "fraud_avl": "N",
        "strawbuyerConCode": [
            {
                "id": "00049",
                "value": "见到代购人"
            },
            {
                "id": "00050",
                "value": "见不到代购人"
            }
        ],
        "fieldConCode": [
            {
                "id": "00051",
                "value": "见到借款人本人"
            },
            {
                "id": "00052",
                "value": "见不到借款人，但见到合同其他当事人"
            },
            {
                "id": "00053",
                "value": "见不到借款人，但见到家人或同事"
            },
            {
                "id": "00054",
                "value": "见不到任何相关人员，但电话可联系"
            },
            {
                "id": "00055",
                "value": "见不到任何相关人员，且电话不可联系"
            }
        ],
        "ncaWriteoffFlag": "",
        "addrConCode": [
            {
                "id": "00001",
                "value": "Valid"
            },
            {
                "id": "00002",
                "value": "Address Invalid"
            }
        ],
        "clientGroupCode": null,
        "fraudCodeList": [
            {
                "id": "20002",
                "value": "Group Fraud"
            },
            {
                "id": "10005",
                "value": "Fake Application"
            },
            {
                "id": "20001",
                "value": "Fake Certification"
            },
            {
                "id": "10004",
                "value": "Fake Authentication"
            },
            {
                "id": "20003",
                "value": "Not Borrower"
            },
            {
                "id": "50001",
                "value": "Risk Reminder"
            }
        ],
        "manualRiskFlag": "N",
        "YesOrNo": [
            {
                "id": "N",
                "value": "N",
                "desc_local": "N",
                "desc_en": "N"
            },
            {
                "id": "Y",
                "value": "Y",
                "desc_local": "Y",
                "desc_en": "Y"
            }
        ],
        "clientCodeList": [
            {
                "id": "00001",
                "value": "P2P Employee"
            },
            {
                "id": "00002",
                "value": "P2P Relatives"
            },
            {
                "id": "00003",
                "value": "Complain"
            },
            {
                "id": "00004",
                "value": "Criminal"
            },
            {
                "id": "10011",
                "value": "Legal"
            },
            {
                "id": "50001",
                "value": "Lawer"
            },
            {
                "id": "50003",
                "value": "Sensitive Group"
            }
        ],
        "vehicleConCode": [
            {
                "id": "00056",
                "value": "见到车辆"
            },
            {
                "id": "00057",
                "value": "见不到车辆"
            }
        ],
        "MultiHeadCode": [
            {
                "id": "00058",
                "value": "Debt To Relatives"
            },
            {
                "id": "00059",
                "value": "Bank Loan"
            },
            {
                "id": "00060",
                "value": "P2P"
            },
            {
                "id": "00061",
                "value": "Multiple Loan"
            },
            {
                "id": "00062",
                "value": "Agent Secued"
            },
            {
                "id": "00063",
                "value": "Lost credit"
            }
        ],
        "collectionPauseFlag": "N",
        "sensitive_avl": "N",
        "fraudCode": null
    }
  });
});

// 保存案件标识信息
const setCaseTagInfo = http.post(`${localUrl}/flag/set`, async ({ request }) => {
  const body = await request.json();

  // 这里可以添加请求数据验证
  // 请求体包含:
  // - seqId, caseId, taskId
  // - 各种 _avl 标识字段 (homeaddr1_avl, workaddr1_avl, fraud_avl, etc.)
  // - 各种代码字段 (ha1, wa1, fraudcode, clientcode, liabilitycode, etc.)

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": null
  });
});

export const caseTag = [getCaseTagView, setCaseTagInfo];
