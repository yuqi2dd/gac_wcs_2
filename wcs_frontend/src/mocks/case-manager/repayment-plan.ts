import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getRepaymentPlan = http.get(`${localUrl}/caseinfo/repaymentplan`, ({ request }) => {
    return HttpResponse.json({
      "code": 200,
      "message": "OK",
      "data": {
        "planList": [
          {
            "repayment_period": "1",
            "repayment_date": "2024-03-15",
            "monthly_payable_principal": "1500.00",
            "monthly_payable_interest": "210.50",
            "monthly_interest": "210.50",
            "monthly_payable_amt": "1710.50",
            "settle_amt": "1710.50",
            "settle_date": "2024-03-14",
            "overdue_days": "0"
          },
          {
            "repayment_period": "2",
            "repayment_date": "2024-04-15",
            "monthly_payable_principal": "1550.00",
            "monthly_payable_interest": "160.50",
            "monthly_interest": "160.50",
            "monthly_payable_amt": "1710.50",
            "settle_amt": "1720.00", 
            "settle_date": "2024-04-20",
            "overdue_days": "5"
          },
          {
            "repayment_period": "3",
            "repayment_date": "2024-05-15",
            "monthly_payable_principal": "1600.00",
            "monthly_payable_interest": "110.50",
            "monthly_interest": "110.50",
            "monthly_payable_amt": "1710.50",
            "settle_amt": null, 
            "settle_date": null, 
            "overdue_days": "21" 
          },
          {
            "repayment_period": "4",
            "repayment_date": "2024-06-15",
            "monthly_payable_principal": "1650.00",
            "monthly_payable_interest": "60.50",
            "monthly_interest": "60.50",
            "monthly_payable_amt": "1710.50",
            "settle_amt": null,
            "settle_date": null,
            "overdue_days": "0"
          }
        ],
        "accountId": "ACTF6DF5802A0A72",
        "conList": [
          { "account_id": "ACTF6DF5802A0A72" },
          { "account_id": "ACT-ALT-001B45C" },
          { "account_id": "ACT-SEC-987XYZ" }
        ],
        "caseId": "16052512261417237989"
      }
    });
  }
);

export const getRepaymentPlanRequest = [getRepaymentPlan];