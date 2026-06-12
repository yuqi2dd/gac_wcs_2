import { http, HttpResponse } from 'msw';

const getPreFeeWaiveOff = http.get(
    /\/waiveoff\/apply(\?.*)?$/,
    () => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
        "userList": [
            {
                "userId": "fj",
                "userNameCn": "fj",
                "userNameEn": "fj",
                "positions": [
                    {
                        "positionId": "VIVOCONALL"
                    }
                ]
            },
            {
                "userId": "zhangaa",
                "userNameCn": "zhangaa",
                "userNameEn": "zhangaa",
                "positions": []
            }
        ],
        "accountIdsMap": [
            {
                "interest_overdue_amt": "200.00",
                "account_id": "ACC_0001",
                "column19": "10",
                "principle_overdue_amt": "5000.00"
            },
            {
                "interest_overdue_amt": "150.00",
                "account_id": "ACC_0002",
                "column19": "20",
                "principle_overdue_amt": "3000.00"
            }
        ],
        "caseId": "CASE_999",
        "totalInt": 8350.00,
        "taskId": "TASK_123"
    }
  });
});


export const getPreFeeWaiveOffRequest = [getPreFeeWaiveOff];
