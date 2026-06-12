import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

// --- F2 单条还款流水记录 ---
export interface PaymentLogItem {
  // PK 字段
  accountNumber: string;
  paymentDate: string | null;
  recordSequence: number;

  // 基本字段
  recordType: string | null;
  paymentAmount: number | null;
  transactionPostingDate: string | null;
  statementDate: string | null;
  paymentTime: string | null;
  bucket: string | null;
  batchNumber: number | null;
  batchSequence: number | null;

  // 费用分摊：消费类（Retail）已出账未付
  rtlUnpaidBilledInt: number | null;
  rtlUnpaidBilledSvchg: number | null;
  rtlUnpaidBilledMiscelFee: number | null;
  rtlUnpaidBilledInsurance: number | null;
  rtlUnpaidBilledMembJoin: number | null;

  // 费用分摊：消费类（Retail）当期
  retailCtdBal: number | null;
  retailCtdInterestAdj: number | null;
  retailCtdSvcChg: number | null;
  retailCtdMscFee: number | null;
  retailCtdInsFee: number | null;
  retailCtdMembJoinFee: number | null;

  // 费用分摊：预借现金类（Cash）已出账未付
  cashUnpaidBilledAdvances: number | null;
  cashUnpaidBilledInt: number | null;
  cashUnpaidBilledSvchg: number | null;

  // 费用分摊：预借现金类（Cash）当期
  cashCtdBal: number | null;
  cashCtdInterestAdj: number | null;
  cashCtdSvcChg: number | null;
}

// --- F2 整体响应 ---
export interface PaymentLogResponse {
  caseId: string;
  accountId: string;
  payments: PaymentLogItem[];
}

@Injectable({
  providedIn: 'root'
})
export class PaymentLogService {
  http = inject(BaseHttpService);

  getPaymentLog(caseId: string): Observable<PaymentLogResponse> {
    return this.http.get<PaymentLogResponse>(`/api/task-detail/payment-log/${caseId}`);
  }
}
