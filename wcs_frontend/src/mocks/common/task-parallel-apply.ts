import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';
import { ParallelApplySaveRequest } from '../../app/pages/common/operate-drawer/parallel-apply/parallel-apply-api.service';

const parallelApplySaveResponse = {
  "code": 200,
  "message": "OK",
  "data": {
    "type": "saved"
  }
};

const refreshCategoryResponse = {
  "code": 200,
  "message": "OK",
  "data": {
    "ajaxString": "CAT1:Task Queue 1:ASSIGN1,CAT2:Task Queue 2:ASSIGN2"
  }
};

const positionsByCategoryResponse = {
  "code": 200,
  "message": "OK",
  "data": {
    "ajaxString": "POS1:Position 1,POS2:Position 2"
  }
};

const usersByPositionResponse = {
  "code": 200,
  "message": "OK",
  "data": {
    "ajaxString": "USER1:User One,USER2:User Two"
  }
};

// 获取并行催收申请预览数据
const getParallelApplyPre = http.get(`${localUrl}/task/manager/pre/parallel`, () => {
  return HttpResponse.json(
    {
      "code": 200,
      "message": "OK",
      "data": {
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
        "litigcoll": "Y",
        "fieldcoll": "N",
        "phonecoll": "N",
        "caseTypeIds": "OTHER-BOWL;LITIG_COLL;",
        "caseId": "15821905939113346994",
        "taskAssignee": "zhangaa",
        "type": "presaved",
        "taskId": "0a5f6280e0e3430ca4b62f1bd992ecac",
        "caseTypes": "其他催收/RAMG OD 1-30 Bucket；诉讼催收/DWAN；",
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
    }
  );
});

// 保存并行催收申请
const saveParallelApply = http.post(`${localUrl}/task/manager/parallel`, async ({ request }) => {
  const body = await request.json() as ParallelApplySaveRequest;
  return HttpResponse.json(parallelApplySaveResponse);
});

// 刷新并行催收数据
const refreshParallelData = http.get(`${localUrl}/task/manager/refresh-parallel-data`, () => {
  return HttpResponse.json(refreshCategoryResponse);
});

// 获取岗位/类别对应关系
const positionsByCategory = http.get(`${localUrl}/batch-transfer/get-positions-by-category`, () => {
  return HttpResponse.json(positionsByCategoryResponse);
});

// 获取用户/岗位对应关系
const usersByPosition = http.get(`${localUrl}/batch-transfer/users/by-position`, () => {
  return HttpResponse.json(usersByPositionResponse);
});

export const taskParallelApply = [
  getParallelApplyPre,
  saveParallelApply,
  // refreshParallelData,
  // positionsByCategory,
  // usersByPosition
];
