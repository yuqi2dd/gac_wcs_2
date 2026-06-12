import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const getLoanAccountList = http.get(`${localUrl}/contract/account/list`, ({ request }) => {
    return HttpResponse.json({
        "code": 200,
        "message": "OK",
        "data": {
            "caseId": "15821905938793626810",
            "outList": [
                {
                    "account_id": "100250",
                    "cust_id_nbr": "510521198605231035",
                    "overdue_date": "2021-03-03",
                    "OVERDUE_DAYS": 1,
                    "overdue_total_amt": 20272.31,
                    "column4": "B"
                },
                {
                    "account_id": "100251",
                    "cust_id_nbr": "310101199001015678",
                    "overdue_date": "2022-05-15",
                    "OVERDUE_DAYS": 45,
                    "overdue_total_amt": 35800.50,
                    "column4": "A"
                },
                {
                    "account_id": "100252",
                    "cust_id_nbr": "440305198512128765",
                    "overdue_date": "2023-08-20",
                    "OVERDUE_DAYS": 120,
                    "overdue_total_amt": 58600.00,
                    "column4": "C"
                },
                {
                    "account_id": "100253",
                    "cust_id_nbr": "110102199203031234",
                    "overdue_date": "2024-01-10",
                    "OVERDUE_DAYS": 15,
                    "overdue_total_amt": 12500.75,
                    "column4": "A"
                }
            ]
        }
    });
});



const getLoanAccountDetail = http.get(`${localUrl}/contract/account/detail`, ({ request }) => {
  const url = new URL(request.url);
  const accountId = url.searchParams.get('accountId');
  
  // 模拟不同账户的详细信息
  const accountDetails: Record<string, any> = {
    "100250": {
      "account_id": "100250",
      "account_no": "100250",
      "loan_id": "L100250",
      "cust_id_nbr": "510521198605231035",
      "overdue_date": "2021-03-03",
      "overdue_days": 1,
      "account_status": "Freezed",
      "account_create_date": "2014-02-26",
      "credit_limit": -10219.83,
      "credit_status": "正常",
      "in_reason": "C1",
      "in_date": "2021-03-01",
      "currency": "156",
      "loan_amount": 50000.00,
      "account_amount": 0.00,
      "bill_date": "2021-02-25",
      "history_reduced_amt": 5000.00,
      "principle_overdue_amt": 10000.00,
      "interest_overdue_amt": 1000.00,
      "overdue_total_amt": 20272.31,
      "remaining_principal": 40000.00,
      "residual_interest": 500.00,
      "total_remaining_amount": 2356988.16,
      "overdue_penalty_amt": 272.31,
      "repaid_principal": 10000.00,
      "interest_paid": 500.00,
      "penalty_paid": 0.00,
      "repaid_amount": 10500.00,
      "et_settle_flag": "N",
      "et_settle_amt": 0.00,
      "number_periods": 24,
      "number_periodsed": 12,
      "number_of_remaining_periods": 12,
      "should_pay_terms": 2083.33,
      "payment": 2083.33,
      "last_pay_amt": 20272.31,
      "last_pay_time": "2024-02-15 10:30:00",
      "cust_withholding_card": "6225881234567890",
      "cust_withholding_bank": "工商银行",
      "withhold_account": "H",
      "loan_institute_id": "INST001",
      "is_first_repayment_overdue": "N",
      "column4": "B",
      "column13": 7.00,
      "column19": 100
    },
    "100251": {
      "account_id": "100251",
      "account_no": "100251",
      "loan_id": "L100251",
      "cust_id_nbr": "310101199001015678",
      "overdue_date": "2022-05-15",
      "overdue_days": 45,
      "account_status": "Active",
      "account_create_date": "2019-05-01",
      "credit_limit": 80000.00,
      "credit_status": "良好",
      "in_reason": "A1",
      "in_date": "2022-05-10",
      "currency": "156",
      "loan_amount": 80000.00,
      "account_amount": 44199.50,
      "bill_date": "2022-05-10",
      "history_reduced_amt": 8000.00,
      "principle_overdue_amt": 25000.00,
      "interest_overdue_amt": 2500.00,
      "overdue_total_amt": 35800.50,
      "remaining_principal": 72000.00,
      "residual_interest": 800.50,
      "total_remaining_amount": 72800.50,
      "overdue_penalty_amt": 1300.50,
      "repaid_principal": 8000.00,
      "interest_paid": 1200.00,
      "penalty_paid": 500.00,
      "repaid_amount": 9700.00,
      "et_settle_flag": "N",
      "et_settle_amt": 0.00,
      "number_periods": 36,
      "number_periodsed": 18,
      "number_of_remaining_periods": 18,
      "should_pay_terms": 2222.22,
      "payment": 2222.22,
      "last_pay_amt": 2222.22,
      "last_pay_time": "2024-04-20 14:15:30",
      "cust_withholding_card": "4367421098765432",
      "cust_withholding_bank": "建设银行",
      "withhold_account": "Y",
      "loan_institute_id": "INST002",
      "is_first_repayment_overdue": "N",
      "column4": "A",
      "column13": 5.50,
      "column19": 200
    },
    "100252": {
      "account_id": "100252",
      "account_no": "100252",
      "loan_id": "L100252",
      "cust_id_nbr": "440305198512128765",
      "overdue_date": "2023-08-20",
      "overdue_days": 120,
      "account_status": "Overdue",
      "account_create_date": "2018-08-01",
      "credit_limit": 120000.00,
      "credit_status": "逾期",
      "in_reason": "D1",
      "in_date": "2023-08-15",
      "currency": "156",
      "loan_amount": 120000.00,
      "account_amount": 61400.00,
      "bill_date": "2023-08-15",
      "history_reduced_amt": 12000.00,
      "principle_overdue_amt": 45000.00,
      "interest_overdue_amt": 5000.00,
      "overdue_total_amt": 58600.00,
      "remaining_principal": 108000.00,
      "residual_interest": 2600.00,
      "total_remaining_amount": 110600.00,
      "overdue_penalty_amt": 8600.00,
      "repaid_principal": 12000.00,
      "interest_paid": 3000.00,
      "penalty_paid": 1500.00,
      "repaid_amount": 16500.00,
      "et_settle_flag": "N",
      "et_settle_amt": 0.00,
      "number_periods": 48,
      "number_periodsed": 24,
      "number_of_remaining_periods": 24,
      "should_pay_terms": 2500.00,
      "payment": 2500.00,
      "last_pay_amt": 2500.00,
      "last_pay_time": "2024-06-10 09:20:45",
      "cust_withholding_card": "5217880123456789",
      "cust_withholding_bank": "农业银行",
      "withhold_account": "N",
      "loan_institute_id": "INST003",
      "is_first_repayment_overdue": "Y",
      "column4": "C",
      "column13": 8.50,
      "column19": 150
    },
    "100253": {
      "account_id": "100253",
      "account_no": "100253",
      "loan_id": "L100253",
      "cust_id_nbr": "110102199203031234",
      "overdue_date": "2024-01-10",
      "overdue_days": 15,
      "account_status": "Active",
      "account_create_date": "2021-03-15",
      "credit_limit": 30000.00,
      "credit_status": "正常",
      "in_reason": "B2",
      "in_date": "2024-01-08",
      "currency": "156",
      "loan_amount": 30000.00,
      "account_amount": 17499.25,
      "bill_date": "2024-01-05",
      "history_reduced_amt": 3000.00,
      "principle_overdue_amt": 10000.00,
      "interest_overdue_amt": 800.00,
      "overdue_total_amt": 12500.75,
      "remaining_principal": 27000.00,
      "residual_interest": 500.75,
      "total_remaining_amount": 27500.75,
      "overdue_penalty_amt": 1700.75,
      "repaid_principal": 3000.00,
      "interest_paid": 600.00,
      "penalty_paid": 200.00,
      "repaid_amount": 3800.00,
      "et_settle_flag": "N",
      "et_settle_amt": 0.00,
      "number_periods": 12,
      "number_periodsed": 6,
      "number_of_remaining_periods": 6,
      "should_pay_terms": 2500.00,
      "payment": 2500.00,
      "last_pay_amt": 2500.00,
      "last_pay_time": "2024-11-25 16:45:20",
      "cust_withholding_card": "6225881234567890",
      "cust_withholding_bank": "中国银行",
      "withhold_account": "Y",
      "loan_institute_id": "INST004",
      "is_first_repayment_overdue": "N",
      "column4": "A",
      "column13": 6.00,
      "column19": 80
    }
  };
  
  // 默认返回第一个账户的详情，如果找不到对应的accountId
  const detail = accountDetails[accountId || "100250"] || accountDetails["100250"];
  
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "allList": detail
    }
  });
});

export const loanAccount = [getLoanAccountList, getLoanAccountDetail];
