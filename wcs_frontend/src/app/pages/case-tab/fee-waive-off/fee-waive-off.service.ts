import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

export interface WaiveoffHistoryItem {
  case_id: string;
  file_id?: string | null;
  proc_inst_id?: string | null;
  procInstId?: string | null;
  apply_man?: string | null;
  waiving_amt?: number | null;
  waived_amt?: number | null;
  create_date?: string | null;
  waive_type?: string | null;
  status?: string | null;
}

export interface FeeWaiveOffDetailItem {
  account_id?: string | null;
  overdue_bj?: number | null;
  overdue_lx?: number | null;
  overdue_fx?: number | null;
  overdue_total_amt?: number | null;
  total_remaining_amount?: number | null;
  waive_pricipal_amt?: number | null;
  waive_interest_amt?: number | null;
  waive_charge_amt?: number | null;
}

export interface PreWaiveOffCancelResponse {
  canCancel?: boolean;
  pass?: boolean;
  isCancel?: 'Y' | 'N';
  failReason?: string;
  reason?: string;
  message?: string;
}

export interface FeeResultItem {
  account_id?: string | null;
  principle_overdue_amt?: number | null;
  interest_overdue_amt?: number | null;
  column19?: number | null;
  overdue_total_amt?: number | null;
  total_remaining_amount?: number | null;
  overdue_days?: number | null;
}

export interface FeeWaiveOffResponse {
  feeResult: FeeResultItem[];
  waiveOffList: WaiveoffHistoryItem[];
  caseId: string;
  taskId: string;
}

@Injectable({
  providedIn: 'root'
})
export class FeeWaiveOffService {
  http = inject(BaseHttpService);

  getFeeWaiveOffList(caseId: string, taskId: string): Observable<FeeWaiveOffResponse> {
    return this.http.get<FeeWaiveOffResponse>(`/waiveoff/list`, { caseId, taskId });
  }

  getFeeListDetail(procInstId: string): Observable<FeeWaiveOffDetailItem[] | { chargeFee?: FeeWaiveOffDetailItem[] }> {
    return this.http.get<FeeWaiveOffDetailItem[] | { chargeFee?: FeeWaiveOffDetailItem[] }>('/waiveoff/detail', { procInstId });
  }

  preWaiveOffCancel(caseId: string, taskId: string, procInstId: string): Observable<PreWaiveOffCancelResponse> {
    return this.http.get<PreWaiveOffCancelResponse>('/waiveoff/cancel/pre', { caseId, taskId, procInstId });
  }

  waiveOffCancel(caseId: string, taskId: string, procInstId: string): Observable<void> {
    return this.http.post<void>('/waiveoff/cancel', { caseId, taskId, procInstId });
  }
}
