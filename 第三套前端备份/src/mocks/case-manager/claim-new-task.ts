import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const claimNewTask = http.post(`${localUrl}/task/manager/claim`, () => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
        "secondSort": "",
        "taskCategoryList": [
            {
                "taskCategoryId": "RAMG_01-30"
            }
        ],
        "firstSort": "",
        "secondOrder": "",
        "firstOrder": "",
        "taskList": {
            "items": [
                {
                    "rownum": 1,
                    "@rowno := 0": 0,
                    "customer_name": "Customer MVL18",
                    "taskId": "7c6c4045528e499fa1314d44d41fe5fb",
                    "taskCategoryId": "RAMG_01-30",
                    "caseId": "15821905939109952589",
                    "statusID": "0300",
                    "totalODDays": 0,
                    "NoFollowUpDays": null,
                    "totalODAmt": 50337.45000,
                    "dealerName": "510223197703040912",
                    "appointTime": null,
                    "userId": "zhangaa",
                    "taskType": "RAMG OD 1-30 Bucket",
                    "lstActionTime": "2021-06-26",
                    "NonreceivablePrin": 0.00000,
                    "createTime": "2021-09-01T09:54:43.000+00:00",
                    "KPTPFlag": null,
                    "accountId": "115961",
                    "isOverAppointDate": "N",
                    "isNotHandle": "N",
                    "caseDeadEndDate": null
                },
            ],
            "total": 22,
            "page": 1,
            "size": 10,
            "pages": 3,
            "first": true,
            "last": false
        },
        "rownumTaskList": [
            {
                "rownum": 1,
                "taskId": "7c6c4045528e499fa1314d44d41fe5fb"
            },
        ],
        "type": "userMode",
        "userGroupMode": "userMode",
        "status": "success"
    }
  });
});


export const claimNewTaskRequest = [claimNewTask];