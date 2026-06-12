import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const getApproveTracking = http.get(`${localUrl}/approve/inquery/viewApproveInfo`, ({ request }) => {

  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
        "taskList": {
            "items": [
                {
                    "account_id": "100250",
                    "title": "关于[Customer HSL1]客户案件的延案申请",
                    "apply_man": "fj",
                    "node_def_name_cn": "Approve1",
                    "create_date": "2021-06-28T03:25:27.000+00:00",
                    "status": "0",
                    "current_user_id": "zx",
                    "last_approve_date": "2021-06-28T03:25:27.000+00:00",
                    "memo": ""
                },
                {
                    "account_id": "100250",
                    "title": "关于关闭诉讼案件[100250 Customer HSL1]的申请",
                    "apply_man": "fj",
                    "node_def_name_cn": "Approve1",
                    "create_date": "2021-06-28T09:41:55.000+00:00",
                    "status": "0",
                    "current_user_id": "zx",
                    "last_approve_date": "2021-06-28T09:41:55.000+00:00",
                    "memo": ""
                },
                {
                    "account_id": null,
                    "title": "[Customer HSL1] FEE Waive Off Application",
                    "apply_man": "fj",
                    "node_def_name_cn": "Approve1",
                    "create_date": "2021-06-28T02:51:24.000+00:00",
                    "status": "3",
                    "current_user_id": "fj",
                    "last_approve_date": "2021-06-28T02:51:24.000+00:00",
                    "memo": "A"
                },
                {
                    "account_id": null,
                    "title": "[Customer HSL1] FEE Waive Off Application",
                    "apply_man": "fj",
                    "node_def_name_cn": "Approve1",
                    "create_date": "2021-06-28T04:00:17.000+00:00",
                    "status": "3",
                    "current_user_id": "fj",
                    "last_approve_date": "2021-06-28T04:00:17.000+00:00",
                    "memo": "ceshi"
                }
            ],
            "total": 4,
            "page": 1,
            "size": 10,
            "pages": 1,
            "first": true,
            "last": true
        },
        "borrow": "Customer HSL1",
        "state": "001"
    }
  });
});

export const approveTracking = [getApproveTracking];
