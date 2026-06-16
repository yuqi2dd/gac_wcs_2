import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

export interface TransactionLogItem {
  accountNumber: string;
  cardNumber: string | null;
  transactionDate: string | null;
  transactionReferenceNumber: string;
  description: string;
  transactionAmount: number;
  transactionType: string;
  transactionTypeDescription: string;
  merchantCode: string | null;
  merchantType: string | null;
  terminalId: string | null;
  reversalIndicator: string;
  transactionCategory: string | null;
  inputTime: string;
  // 新增扩展字段
  postingDate: string | null;
  postingCurrency: string | null;
  transactionSourceCode: string | null;
  authorizationCode: string | null;
  batchCode: string | null;
  batchSequence: string | null;
  merchantCity: string | null;
  merchantCountry: string | null;
  acquirerReferenceNumber: string | null;
  transactionCurrencyCode: string | null;
  transactionAmountLocal: number | null;
  posEntryMode: string | null;
}

export interface TransactionLogResponse {
  caseId: string;
  accountId: string;
  transactions: TransactionLogItem[];
}

@Injectable({
  providedIn: 'root'
})
export class TransactionLogService {
  http = inject(BaseHttpService);

  getTransactionLog(caseId: string): Observable<TransactionLogResponse> {
    return this.http.get<TransactionLogResponse>(`/api/task-detail/transaction-log/${caseId}`);
  }
}
