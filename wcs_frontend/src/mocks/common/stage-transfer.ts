import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

// 获取转阶段预览数据
const getStageTransferPre = http.get(`${localUrl}/stage-transfer/pre`, ({ request }) => {
  const url = new URL(request.url);
  const taskId = url.searchParams.get('taskId');
  const caseId = url.searchParams.get('caseId');

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "userList": [
        {
          "userId": "zx",
          "orgId": null,
          "employeeNum": "zx",
          "userNameCn": "zx",
          "userNameEn": "zx",
          "employeeIdNum": "412728392047382743",
          "salaryClass": null,
          "employeeOutName": null,
          "phoneNum": "18920541568",
          "phoneExtNum": "",
          "joinDate": null,
          "dimissionDate": null,
          "nativePlace": null,
          "memo": "",
          "password": "24b4511b36ae35c1f232602c9694c065",
          "kpiResult": null,
          "mlId": null,
          "position": null,
          "loginS": 0,
          "loginE": 24,
          "pwdDteS": "2019-02-19T16:00:00.000+00:00",
          "pwdDteE": "2022-12-31T16:00:00.000+00:00",
          "haltCode": "N",
          "haltReason": null,
          "haltDate": null,
          "lstLoginTime": "2022-01-23T12:01:46.000+00:00",
          "createTime": "2019-02-20T02:51:29.000+00:00",
          "updateTime": "2019-04-10T09:16:46.000+00:00",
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
      "caseId": caseId || "15821905938869616158",
      "taskAssignee": "zhangaa",
      "parentPositionId": "OUT1010102",
      "type": "presaved",
      "taskId": taskId || "9fbde8323c604b578eb1bd9aa1750532",
      "caseType": {
        "caseTypeId": "OTHER-BOWL",
        "caseTypeNameCn": "其他催收",
        "caseTypeNameEn": "Other Collection"
      },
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

// 保存转阶段
const saveStageTransfer = http.post(`${localUrl}/stage-transfer/save`, async ({ request }) => {
  const body = await request.json();

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": null
  });
});

export const stageTransfer = [
  getStageTransferPre,
  saveStageTransfer
];
