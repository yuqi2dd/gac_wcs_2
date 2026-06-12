import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface batchwaiveApproveData {
  accountId?: string;
  customerName?: string;
  waiverlist: waiverlist[];
  totalWaiveAmt?: number;
  waiveReason: string;
  overMaxWaiveAmt: 'Y' | 'N';
  procInstId: procInst;
  traceList: traceList[];
  lastApprove: userList[];
  type?: string;
  isApprove?: string;
  approveStage?: string;
}

export interface procInst {
  status?: string;
}

export interface ApprovalPayload {
  procInstId: string;
  id: string;
  overMaxWaiveAmt: 'Y' | 'N';
  approver: string;
  comments: string;
}

export interface waiverlist {
  waiveType: string;
  amtWhenWaive: string;
  waivePercent: string;
  waiveAmt: string;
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

export interface batchwaiveSubmitData {
  accountId: string;
  customerName: string;
  totalWaiveAmt: number;
  waiveReason: string;
  isApprove: '0' | '1' | '2' | '3';
  waiverlist: WaiverItem[];
}

export interface WaiverItem {
  waiveType: '1' | '2' | '3' | '4' | '5' | '6' | '7' | '8';
  amtWhenWaive: number;
  waivePercent: number;
  waiveAmt: number;
  isSyn?: 'Y' | 'N';
  synMsg?: string;
}

export interface waiveHistory {
  record2: record2;
}

export interface record2 {
  waiveType: string;
  waiveAmt: number;
  waivePercent: number;
  proposer: string;
  createDt: string;
  waiveRental: string;
  chargeCode: string;
  isApprove: string;
  isSyn: string;
  synMsg: string;
}

@Injectable({
  providedIn: 'root'
})
export class batchwaiveApproveService {
  http = inject(BaseHttpService);
  /**
   * 获取审批件列表
   */
  public getBatchwaiveApproveList(procInstId: string): Observable<batchwaiveApproveData> {
    return this.http.get<batchwaiveApproveData>(`/waiveoff/batch/approve`, { procInstId });
  }

  public submitApproval(payload: ApprovalPayload): Observable<batchwaiveSubmitData> {
    return this.http.post<batchwaiveSubmitData>(`/waiveoff/batch/approve`, payload);
  }

  public submitReject(procInstId: string): Observable<string> {
    return this.http.post<string>(`/waiveoff/batch/reject`, procInstId);
  }

  public getWaiverHistory(procInstId: string): Observable<waiveHistory[]> {
    return this.http.get<waiveHistory[]>(`/waiveoff/history`, procInstId);
  }
}
