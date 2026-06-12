import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

// 获取转队列预览数据
const getTaskQueueTransferPre = http.get(`${localUrl}/task/manager/pre-transfer`, ({ request }) => {
  const url = new URL(request.url);
  const taskId = url.searchParams.get('taskId');
  const caseId = url.searchParams.get('caseId');
  const taskCategoryId = url.searchParams.get('taskCategoryId');

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "caseId": caseId || "15821905938869616158",
      "categoryList": [
        {
          "taskCategoryId": "CBS150-179",
          "caseTypeId": "OTHER-BOWL",
          "taskCategoryNameCn": "CBS150-179 Bucket",
          "taskCategoryNameEn": "CBS150-179 Bucket",
          "hangupFlag": "N",
          "assignMethod": "USER",
          "assignStrategy": "COUNTAMOUNTBALANCE",
          "hand": "",
          "isSysCategory": "N",
          "assignUrl": null,
          "contentTemplates": [],
          "caseDeadEndDate": null
        },
        {
          "taskCategoryId": "CBS180-209",
          "caseTypeId": "OTHER-BOWL",
          "taskCategoryNameCn": "CBS180-209 Bucket",
          "taskCategoryNameEn": "CBS180-209 Bucket",
          "hangupFlag": "N",
          "assignMethod": "USER",
          "assignStrategy": "COUNTAMOUNTBALANCE",
          "hand": "",
          "isSysCategory": "N",
          "assignUrl": null,
          "contentTemplates": [],
          "caseDeadEndDate": null
        },
        {
          "taskCategoryId": "CBSG-TLEAD",
          "caseTypeId": "OTHER-BOWL",
          "taskCategoryNameCn": "CBSG Team Leader Bucket",
          "taskCategoryNameEn": "CBSG Team Leader Bucket",
          "hangupFlag": "Y",
          "assignMethod": "GROUP",
          "assignStrategy": "COUNTAMOUNTBALANCE",
          "hand": "",
          "isSysCategory": "N",
          "assignUrl": null,
          "contentTemplates": [],
          "caseDeadEndDate": null
        },
        {
          "taskCategoryId": "CBSG_210__",
          "caseTypeId": "OTHER-BOWL",
          "taskCategoryNameCn": "CBSG_210 Above Bucket",
          "taskCategoryNameEn": "CBSG_210 Above Bucket",
          "hangupFlag": "N",
          "assignMethod": "USER",
          "assignStrategy": "COUNTAMOUNTBALANCE",
          "hand": "",
          "isSysCategory": "N",
          "assignUrl": null,
          "contentTemplates": [],
          "caseDeadEndDate": null
        },
        {
          "taskCategoryId": "NO_MATCHED",
          "caseTypeId": "OTHER-BOWL",
          "taskCategoryNameCn": "No Match Bucket",
          "taskCategoryNameEn": "No Match Bucket",
          "hangupFlag": "N",
          "assignMethod": "USER",
          "assignStrategy": "COUNTAMOUNTBALANCE",
          "hand": null,
          "isSysCategory": "Y",
          "assignUrl": null,
          "contentTemplates": [],
          "caseDeadEndDate": null
        },
        {
          "taskCategoryId": "RAM121-150",
          "caseTypeId": "OTHER-BOWL",
          "taskCategoryNameCn": "RAM121-150 Bucket",
          "taskCategoryNameEn": "RAM121-150 Bucket",
          "hangupFlag": "N",
          "assignMethod": "USER",
          "assignStrategy": "COUNTAMOUNTBALANCE",
          "hand": "",
          "isSysCategory": "N",
          "assignUrl": null,
          "contentTemplates": [],
          "caseDeadEndDate": null
        },
        {
          "taskCategoryId": "RAM151-180",
          "caseTypeId": "OTHER-BOWL",
          "taskCategoryNameCn": "RAM151-180 Bucket",
          "taskCategoryNameEn": "RAM151-180 Bucket",
          "hangupFlag": "N",
          "assignMethod": "USER",
          "assignStrategy": "COUNTAMOUNTBALANCE",
          "hand": "",
          "isSysCategory": "N",
          "assignUrl": null,
          "contentTemplates": [],
          "caseDeadEndDate": null
        },
        {
          "taskCategoryId": "RAM181-210",
          "caseTypeId": "OTHER-BOWL",
          "taskCategoryNameCn": "RAM181-210 Bucket",
          "taskCategoryNameEn": "RAM181-210 Bucket",
          "hangupFlag": "N",
          "assignMethod": "USER",
          "assignStrategy": "COUNTAMOUNTBALANCE",
          "hand": "",
          "isSysCategory": "N",
          "assignUrl": null,
          "contentTemplates": [],
          "caseDeadEndDate": null
        },
        {
          "taskCategoryId": "RAMG-INTTL",
          "caseTypeId": "OTHER-BOWL",
          "taskCategoryNameCn": "RAMG Team leader Bucket",
          "taskCategoryNameEn": "RAMG Internal Team leader Bucket",
          "hangupFlag": "Y",
          "assignMethod": "GROUP",
          "assignStrategy": "COUNTAMOUNTBALANCE",
          "hand": "",
          "isSysCategory": "N",
          "assignUrl": null,
          "contentTemplates": [],
          "caseDeadEndDate": null
        },
        {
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
      ],
      "taskId": taskId || "9fbde8323c604b578eb1bd9aa1750532"
    }
  });
});

// 根据任务队列获取岗位列表
const getPositionsByCategory = http.get(`${localUrl}/positions/by-category`, ({ request }) => {
  const url = new URL(request.url);
  const targetCategoryId = url.searchParams.get('targetCategoryId');

  // 根据不同的任务队列返回不同的岗位数据
  const positionData: Record<string, string> = {
    'CBS150-179': ':--,OUT1000001:CBS150-179 Position 1,OUT1000002:CBS150-179 Position 2',
    'CBS180-209': ':--,OUT1000000:CBSG collection manager-1,OUT1000003:CBSG collection manager-2',
    'CBSG-TLEAD': ':--,OUT1000004:Team Leader Position 1,OUT1000005:Team Leader Position 2',
    'RAMG_01-30': ':--,OUT1010102:RAMG Position 1,OUT1010103:RAMG Position 2',
    'RAM121-150': ':--,OUT1020101:RAM Position 1,OUT1020102:RAM Position 2',
  };

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "ajaxString": positionData[targetCategoryId || ''] || ':--,OUT1000000:Default Position'
    }
  });
});

// 根据岗位获取用户列表
const getUsersByPosition = http.get(`${localUrl}/users/by-position`, ({ request }) => {
  const url = new URL(request.url);
  const positionId = url.searchParams.get('positionId');

  // 根据不同的岗位返回不同的用户数据
  const userData: Record<string, string> = {
    'OUT1000000': ':--,TinaRodriguez,zhangaa,wangbb',
    'OUT1000001': ':--,user1,user2,user3',
    'OUT1000002': ':--,lisi,zhangsan,wangwu',
    'OUT1010102': ':--,admin,collector1,collector2',
    'DIS0000000': ':--,TinaRodriguez,zhangaa',
  };

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "ajaxString": userData[positionId || ''] || ':--,defaultUser'
    }
  });
});

// 保存转队列
const saveTaskQueueTransfer = http.post(`${localUrl}/task/manager/transfer`, async ({ request }) => {
  const body = await request.json();

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": null
  });
});

export const taskQueueTransfer = [
  getTaskQueueTransferPre,
  getPositionsByCategory,
  getUsersByPosition,
  saveTaskQueueTransfer
];
