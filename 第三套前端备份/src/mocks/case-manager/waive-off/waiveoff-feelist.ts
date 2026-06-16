import { http, HttpResponse } from 'msw';

const getFeeWaiveOffList = http.get(
    /\/waiveoff\/list(\?.*)?$/,
    () => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
        "feeResult": [
            {
                "account_id": "ACC_001",
                "principle_overdue_amt": 5000.00,
                "interest_overdue_amt": 200.00,
                "column19": 10,
                "overdue_total_amt": 5200.00,
                "total_remaining_amount": 15000.00,
                "overdue_days": 35
            },
            {
                "account_id": "ACC_002",
                "principle_overdue_amt": 5000.00,
                "interest_overdue_amt": 200.00,
                "column19": 10,
                "overdue_total_amt": 5200.00,
                "total_remaining_amount": 15000.00,
                "overdue_days": 35
            }
        ],
        "waiveOffList": [
            {
                "case_id": "CASE2025001",
                "file_id": "F_001",
                "proc_inst_id": "P_TEST_999",
                "apply_man": "Admin",
                "waiving_amt": 888.00000,
                "waived_amt": 888.00000,
                "create_date": "2025-12-16T23:31:34.000+00:00",
                "waive_type": "T1",
                "status": "1"
            },  
            {
                "case_id": "CASE2025002",
                "file_id": "F_001",
                "proc_inst_id": "P_TEST_999",
                "apply_man": "Admin",
                "waiving_amt": 888.00000,
                "waived_amt": 888.00000,
                "create_date": "2025-12-16T23:31:34.000+00:00",
                "waive_type": "T1",
                "status": "0"
            }
        ],
        "caseId": "CASE2025001",
        "taskId": "123"
    }
  });
});


export const getFeeWaiveOffListRequest = [getFeeWaiveOffList];