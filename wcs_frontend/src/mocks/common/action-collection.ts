import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

// 保存行动记录
const saveActionCollection = http.post(`${localUrl}/cust-collection/save`, async ({ request }) => {
    const body: any = await request.json().catch(() => ({}));
    const isNextTask = body?.type === 'getNextTask';

    return HttpResponse.json({
        "code": 200,
        "message": "OK",
        "data": isNextTask
            ? {
                "redirect": null,
                "result": "getNextTask",
                "rownum": 1,
                "taskCategoryId": null,
                "taskId": "1f60a2c1498d4290b052e7debb056f89",
                "caseType": null,
                "taskQueue": null
            }
            : {
                "redirect": null
            }
    });
});

// 跳过并处理下一个任务
const skipAndNextTask = http.post(`${localUrl}/cust-collection/skip`, async ({ request }) => {
    const body: any = await request.json().catch(() => ({}));

    return HttpResponse.json({
        "code": 200,
        "message": "OK",
        "data": {
            "redirect": null,
            "result": "getNextTask",
            "rownum": typeof body?.rownum === 'number' ? body.rownum : 1,
            "taskCategoryId": body?.taskCategoryId || "RAMG_01-30",
            "taskId": body?.taskId || "0a5f6280e0e3430ca4b62f1bd992ecac",
            "caseType": "OTHER-BOWL",
            "taskQueue": body?.taskQueue ?? null
        }
    });
});

// 人工任务关闭
const closeManualTask = http.post(`${localUrl}/task/manager/close/manual`, async ({ request }) => {
    const body: any = await request.json().catch(() => ({}));

    return HttpResponse.json({
        "code": 200,
        "message": "OK",
        "data": {
            "assignRuleTaskCategoryId": "158219059test346994",
            "redirect": "/base/task/tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList",
            "taskCategoryId": body?.taskCategoryId || "15821905939113346994"
        }
    });
});

export const actionCollection = [
    saveActionCollection,
    skipAndNextTask,
    closeManualTask
];
