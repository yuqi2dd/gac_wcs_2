import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

export interface LoanAccountData {
  account_id: string;
  account_no: string;
  loan_id: string;
  cust_id_nbr: string;
  overdue_date: string;
  overdue_days: number;
  account_status: string;
  account_create_date: string;
  credit_limit: number;
  credit_status: string | null;
  in_reason: string;
  in_date: string | null;
  currency: string;
  loan_amount: number | null;
  account_amount: number;
  bill_date: string | null;
  history_reduced_amt: number | null;
  principle_overdue_amt: number;
  interest_overdue_amt: number;
  overdue_total_amt: number;
  remaining_principal: number;
  residual_interest: number;
  total_remaining_amount: number;
  overdue_penalty_amt: number | null;
  repaid_principal: number | null;
  interest_paid: number | null;
  penalty_paid: number | null;
  repaid_amount: number | null;
  et_settle_flag: string | null;
  et_settle_amt: number | null;
  number_periods: number | null;
  number_periodsed: number | null;
  number_of_remaining_periods: number | null;
  should_pay_terms: number | null;
  payment: number | null;
  last_pay_amt: number;
  last_pay_time: string | null;
  cust_withholding_card: string | null;
  cust_withholding_bank: string | null;
  withhold_account: string | null;
  loan_institute_id: string | null;
  is_first_repayment_overdue: string | null;
  column1: string | null;
  column2: string | null;
  column3: string | null;
  column4: string | null;
  column5: string | null;
  column6: string | null;
  column7: string | null;
  column8: string | null;
  column9: string | null;
  column10: string | null;
  column11: string | null;
  column12: string | null;
  column13: number | null;
  column14: string | null;
  column15: string | null;
  column16: string | null;
  column17: string | null;
  column18: string | null;
  column19: number | null;
  column20: string | null;
  column21: string | null;
}

export interface LoanAccountListItem {
  account_id: string;
  cust_id_nbr: string;
  overdue_date: string;
  OVERDUE_DAYS: number;
  overdue_total_amt: number;
  column4: string;
}

export interface LoanAccountListResponse {
  caseId: string;
  outList: LoanAccountListItem[];
}

export interface LoanAccountResponse {
  allList: LoanAccountData;
}

@Injectable({
  providedIn: 'root'
})
export class LoanAccountService {
  http = inject(BaseHttpService);

  getLoanAccountList(accountId: string, caseId: string): Observable<LoanAccountListResponse> {
    return this.http.get<LoanAccountListResponse>(`/contract/account/list`, { accountId, caseId, accountType: 'loan' });
  }

  getLoanAccountDetail(accountId: string, caseId: string): Observable<LoanAccountResponse> {
    return this.http.get<LoanAccountResponse>(`/contract/account/detail`, { accountId, caseId });
  }
}
