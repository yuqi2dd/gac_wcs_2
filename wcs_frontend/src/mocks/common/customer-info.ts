import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';
import { getMockDefaultSmsPhone } from './sms-default-set';
import { getMockDefaultMailingAddress } from './mailing-default-set';

// 获取客户信息视图数据
const getCustomerInfoView = http.get(`${localUrl}/customer-info/view`, ({ request }) => {
  const url = new URL(request.url);
  const taskId = url.searchParams.get('taskId');
  const caseId = url.searchParams.get('caseId');
    const accountId = '117092';

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
        "emailList": "",
        "wcsEmailList": [
            {
                "bpRole": "借款人",
                "bpName": "张三",
                "emailDetail": "zhangsan@example.com",
                "msgSource": "核心系统",
                "validateInfo": "有效"
            },
            {
                "bpRole": "担保人",
                "bpName": "李四",
                "emailDetail": "lisi@example.com",
                "msgSource": "WCS",
                "validateInfo": "有效"
            }
        ],
        "phoneList": [
            {
                "contractId": "117092",
                "bpId": "CSR01BAA8BF9FF2D",
                "bpName": "张三",
                "bpRole": "借款人",
                "bpRoleCde": "B",
                "phoneType": "手机",
                "phoneTypeCde": "MOBILE",
                "phoneNo": "13812345678",
                "countryCode": "+86",
                "areaCode": null,
                "phoneSeq": "1",
                "msgSource": "核心系统",
                "validateInfo": "有效"
            },
            {
                "contractId": "117092",
                "bpId": "CSR01BAA8BF9FF2D",
                "bpName": "张三",
                "bpRole": "借款人",
                "bpRoleCde": "B",
                "phoneType": "固话",
                "phoneTypeCde": "LANDLINE",
                "phoneNo": "01088888888",
                "countryCode": "+86",
                "areaCode": "010",
                "phoneSeq": "2",
                "msgSource": "核心系统",
                "validateInfo": "有效"
            },
            {
                "contractId": "117092",
                "bpId": "CSR01BAA8BF9FF2E",
                "bpName": "李四",
                "bpRole": "担保人",
                "bpRoleCde": "G",
                "phoneType": "手机",
                "phoneTypeCde": "MOBILE",
                "phoneNo": "13987654321",
                "countryCode": "+86",
                "areaCode": null,
                "phoneSeq": "3",
                "msgSource": "WCS",
                "validateInfo": "有效"
            }
        ],
        "defaultSMS": {
            "contractId": accountId,
            "bpName": "张三",
            "bpRole": "借款人",
            "bpRoleCde": "00003",
            "isDefault": "Y",
            "defaultPhoneNo": getMockDefaultSmsPhone(accountId),
            "defaultTypeCde": "00003",
            "msgSource": null
        },
        "type": "presaved",
        "caseType": {
            "caseTypeId": "OTHER-BOWL",
            "caseTypeNameCn": "其他催收",
            "caseTypeNameEn": "Other Collection"
        },
        "accountId": accountId,
        "userList": [
            {
                "userId": "CharlesSantiago",
                "orgId": null,
                "employeeNum": "CharlesSantiago",
                "userNameCn": "Charles Santiago",
                "userNameEn": "Charles Santiago",
                "employeeIdNum": "CharlesSantiago",
                "salaryClass": null,
                "employeeOutName": null,
                "phoneNum": "888888888888",
                "phoneExtNum": "",
                "joinDate": null,
                "dimissionDate": null,
                "nativePlace": null,
                "memo": "",
                "password": "1cc87a5f4d8bd57df76a9a1cb5e31841",
                "kpiResult": null,
                "mlId": null,
                "position": null,
                "loginS": 0,
                "loginE": 24,
                "pwdDteS": "2021-06-24T16:00:00.000+00:00",
                "pwdDteE": "2025-06-24T16:00:00.000+00:00",
                "haltCode": "N",
                "haltReason": null,
                "haltDate": null,
                "lstLoginTime": "2021-07-01T08:43:33.000+00:00",
                "createTime": "2021-06-25T09:08:30.000+00:00",
                "updateTime": "2021-07-01T01:23:43.000+00:00",
                "positions": [],
                "histryPWD1": null,
                "histryPWD2": null,
                "histryPWD3": null,
                "workStauts": "001",
                "isentrustment": null,
                "callName": null,
                "ssoId": null
            }
        ],
        "wcsAddressList": [],
        "defaultMailingAddress": {
            "contractId": "117092",
            "bpName": "张三",
            "bpRole": "借款人",
            "bpRoleCde": "00003",
            "isMailingDefault": "Y",
            "defaultAddressDetail": getMockDefaultMailingAddress(accountId),
            "defaultTypeCde": "00003",
            "msgSource": null
        },
        "addressList": [
            {
                "contractId": "117092",
                "bpId": "510211197112202216",
                "bpName": "Customer MVL20",
                "bpRole": "借款人",
                "bpRoleCde": "B",
                "addressType": "B",
                "addressTypeCde": "B",
                "addressSeq": "1",
                "stateCde": null,
                "stateDsc": null,
                "cityCde": null,
                "cityDsc": null,
                "addressDetail": "BLOCK 12 LOT 44 LA ALDEA BUENA MACTAN (PC: 6015)",
                "msgSource": "核心",
                "postCode": null,
                "validateInfo": ""
            },
            {
                "contractId": "117092",
                "bpId": "510211197112202216",
                "bpName": "Customer MVL20",
                "bpRole": "担保人",
                "bpRoleCde": "B",
                "addressType": "B",
                "addressTypeCde": "B",
                "addressSeq": "2",
                "stateCde": null,
                "stateDsc": null,
                "cityCde": null,
                "cityDsc": null,
                "addressDetail": "BLOCK 12 LOT 44 LA ALDEA BUENA MACTAN (PC: 6015)",
                "msgSource": "核心",
                "postCode": null,
                "validateInfo": ""
            }
        ],
        "caseId": caseId || "15821905939113346994",
        "taskAssignee": "zhangaa",
        "taskId": taskId || "5c4063d996e94c7aa201ff3567541a7e",
        "wcsPhoneList": [],
        "taskCategory": {
            "taskCategoryId": "RAMG_01-30",
            "caseTypeId": "OTHER-BOWL",
            "taskCategoryNameCn": "RAMG OD 1-30 Bucket",
            "taskCategoryNameEn": "RAMG OD 1-30 Bucket",
            "hangupFlag": "N",
            "assignMethod": "USER",
            "assignStrategy": "COUNTAMOUNTBALANCE",
            "hand": "",
            "isSysCategory": "N",
            "assignUrl": null,
            "contentTemplates": [],
            "caseDeadEndDate": null
        }
    }
  });
});

export const customerInfo = [
  getCustomerInfoView
];
