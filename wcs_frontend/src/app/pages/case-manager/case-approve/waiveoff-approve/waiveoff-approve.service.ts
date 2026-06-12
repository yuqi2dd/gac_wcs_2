import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface WaiveoffApproveData {
  isCheck: 'Y' | 'N';
  totalWaive: number;
  chargeFee: chargeFee[];
  overMaxWaiveAmt: 'Y' | 'N';
  caseSum: caseSum;
  waiveOff: WaiveOffDetail;
  procInst: procInst;
  traceList: traceList[];
  userList?: userList[];
}

export interface caseSum {
  overdueDD?: number;
}

export interface procInst {
  institute: string;
  applyMan: string;
  memo: string;
  status: string;
}

export type WaiveoffTableDisplayData = WaiveOffDetail & procInst;

export interface ApprovalPayload {
  waiveType: '1';
  procInstId: string;
  id: string;
  overMaxWaiveAmt: 'Y' | 'N';
  approver: string;
  waiveReason: string;
}

export interface WaiveOffDetail {
  procInstId: string;
  id?: string;
  fileId?: string;
  caseId: string;
  waive_type?: string;
  waive_percent?: string | number;
  totalWaive?: string | number;
}

export interface traceList {
  nodeDefName?: string;
  userNameCn?: string;
  handleTime?: string;
  comments?: string;
}

export interface userList {
  userId?: string;
  userNameI18N?: string;
}

export interface chargeFee {
  account_id?: string;
  principle_overdue_amt?: string;
  interest_overdue_amt?: string;
  column19?: string;
  overdue_total_amt?: string;
  total_remaining_amount?: string;
  waive_pricipal_amt?: string;
  waive_interest_amt?: string;
  waive_charge_amt: string;
}

export interface WaiveoffSubmitData {
  waivePercent?: string;
  waiveAmt?: string;
  waiveReason?: string;
  isApprove?: string;
}

export interface WaiveoffRejectPayload {
  procInstId: string;
  comments: string;
}

@Injectable({
  providedIn: 'root'
})
export class waiveoffApproveService {
  http = inject(BaseHttpService);
  /**
   * 获取审批件列表
   */
  public getWaiveoffApproveList(procInstId: string): Observable<WaiveoffApproveData> {
    return this.http.get<WaiveoffApproveData>(`/waiveoff/approve`, { procInstId });
  }

  public submitApproval(payload: ApprovalPayload): Observable<WaiveoffSubmitData> {
    return this.http.post<WaiveoffSubmitData>(`/waiveoff/approve`, payload);
  }

  public submitReject(payload: WaiveoffRejectPayload): Observable<string> {
    return this.http.post<string>(`/waiveoff/reject`, payload);
  }
}
