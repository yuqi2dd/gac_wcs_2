import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface rentalInstApproveData {
  isCheck: 'Y' | 'N';
  overMaxWaiveAmt: 'Y' | 'N';
  accountId: string;
  customerName: string;
  rentalInterest: rentalInterest;
  waiveOff: waiveOff;
  lastApprove: userList[];
  traceList: traceList[];
  procInst: procInst;
}
export interface waiveOff {
  procInstId?: string;
  id?: string;
  approveStage?: string;
  waiveAmt?: number;
  waivePercent?: number;
  waiveReason?: string;
}

export interface userList {
  userId?: string;
  userNameI18N?: string;
}

export interface traceList {
  nodeDefName?: string;
  userNameCn?: string;
  handleTime?: string;
  comments?: string;
}

export interface rentalInterest {
  RENTAL_ID?: string;
  INTEREST_AMT?: number;
}

export interface procInst {
  status?: string;
}

export interface ApprovalPayload {
  procInstId: string;
  id: string;
  overMaxWaiveAmt: 'Y' | 'N';
  chargeAmt?: number;
  approver: string;
  Reason: string;
}

@Injectable({
  providedIn: 'root'
})
export class rentalInstApproveService {
  http = inject(BaseHttpService);
  /**
   * 获取审批件列表
   */
  public getrentalInstApproveList(procInstId: string): Observable<rentalInstApproveData> {
    return this.http.get<rentalInstApproveData>(`/waiveoff/rental/approve`, { procInstId });
  }

  public submitApproval(payload: ApprovalPayload): Observable<string> {
    return this.http.post<string>(`/waiveoff/approve`, payload);
  }

  public submitReject(procInstId: string): Observable<string> {
    return this.http.post<string>(`/waiveoff/reject`, procInstId);
  }
}
