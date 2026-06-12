import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const getCustomerInfo = http.get(`${localUrl}/customer/view/:caseId`, () => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
        "personMap": {
            "account_id": "100250",
            "account_status": "Freezed",
            "customer_name": "Customer HSL1",
            "cust_mobile_phone": "60523103",
            "cust_id_nbr": "510521198605231035",
            "loan_institute_id": null,
            "column3": null,
            "account_amt": null,
            "number_periods": null,
            "monthly_payable_amt": 0.00,
            "column13": 7.00,
            "account_create_date": "2014-02-26",
            "monthly_payable_principal": 0.00,
            "monthly_payable_interest": 0.00,
            "monthly_interest": 0.00,
            "repayment_date": null,
            "first_pay_date": null,
            "last_pay_time": null,
            "cust_email": "",
            "professional_identification": "",
            "cust_cn_name": "Customer HSL1",
            "cust_annual_sal": "",
            "custidnbr": "5105**********1035"
        },
        "financeMap": {
            "number_periodsed": null,
            "repaid_amount": 0.00,
            "repaid_principal": 0.00,
            "interest_paid": 0.00,
            "penalty_paid": 0.00,
            "number_of_remaining_periods": null,
            "total_remaining_amount": 2356988.16,
            "remaining_principal": 0.00,
            "residual_interest": 0.00,
            "history_reduced_amt": 0.00,
            "pre_settle_amt": 0.00,
            "deduction_bank": null,
            "deduction_bank_cardnbr": "5001**********6754"
        },
        "account": [
            {
                "update_time": "2014-02-26",
                "payer": "张三",
                "contracted_bank": "银行",
                "contracted_bank_carnbr": "5001**********6754",
                "band_bind_phone": 13123154567
            }
        ],
        "caseId": "15821905938793626810",
        "success": true
    }
  });
});

export const customerInfo = [getCustomerInfo];