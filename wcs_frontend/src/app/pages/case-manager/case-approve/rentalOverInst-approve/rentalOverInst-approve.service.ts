import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface rentalOverInstApproveData {
  isCheck: 'Y' | 'N';
  overMaxWaiveAmt: 'Y' | 'N';
  accountId: string;
  customerName: string;
  rentalOverAmt: Map;
  waiveOff: waiveOff;
  lastApprove: userList[];
  traceList: traceList[];
  procInst: procInst;
}
export interface waiveOff {
  procInstId?: string;
  id?: string;
  approveStage?: string;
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

export interface Map {
  RENTAL_ID?: string;
  NET_OVERDUE_AMT?: number;
  FROM_OVERDUE_DTE?: string;
  TO_OVERDUE_DTE?: string;
}

export interface procInst {
  status?: string;
}

export interface ApprovalPayload {
  procInstId: string;
  id: string;
  overMaxWaiveAmt: 'Y' | 'N';
  approver: string;
  Reason: string;
}

@Injectable({
  providedIn: 'root'
})
export class rentalOverInstApproveService {
  http = inject(BaseHttpService);
  /**
   * 获取审批件列表
   */
  public getrentalOverInstApproveList(procInstId: string): Observable<rentalOverInstApproveData> {
    return this.http.get<rentalOverInstApproveData>(`/waiveoff/approve`, { procInstId });
  }

  public submitApproval(payload: ApprovalPayload): Observable<string> {
    return this.http.post<string>(`/waiveoff/approve`, payload);
  }

  public submitReject(procInstId: string): Observable<string> {
    return this.http.post<string>(`/waiveoff/reject`, procInstId);
  }
}
