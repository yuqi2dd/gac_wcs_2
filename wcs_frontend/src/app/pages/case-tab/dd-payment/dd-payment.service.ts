import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

export interface DDPaymentItem {
  buckle_time: string;
  chargebacks_date: string;
  chargebacks_amount: number;
  payer: string;
  bank_number: string;
  bank_account: string;
  chargebacks_result: string;
  bank_memo: string;
  bank_summary: string;
}

export interface AccountItem {
  account_id: string;
}

export interface DDPaymentResponse {
  chargeList: DDPaymentItem[];
  accountId: string;
  deductionResult: string;
  conList: AccountItem[];
  caseId: string;
}

@Injectable({
  providedIn: 'root'
})
export class DDPaymentService {
  http = inject(BaseHttpService);

  getDDPaymentView(caseId: string, accountId?: string, deductionResult?: string): Observable<DDPaymentResponse> {
    const params: NzSafeAny = {
      caseId,
      accountId: accountId || '',
      deductionResult: deductionResult || 'S'
    };
    return this.http.get<DDPaymentResponse>('/case/query/ddpayment/view', params);
  }
}
