import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface DelayCaseApproveData {
  // position_name:string;
  procInst: procInst;
  caseSumNewJoin: caseSumNewJoin;
  caseSumNew: caseSumNew;
  create_time: string;
  delay_date: string;
  traceList: traceList[];
}

export interface procInst {
  applyMan?: string;
  memo?: string;
  status: string;
}

export interface caseSumNewJoin {
  caseDeadEndDate?: string;
}

export interface caseSumNew {
  overdueDD?: string;
}

export interface traceList {
  nodeDefName?: string;
  userNameCn?: string;
  handleTime?: string;
  comments?: string;
}

export interface ApprovalPayload {
  procInstId: string;
  Reason: string;
}

@Injectable({
  providedIn: 'root'
})
export class delayCaseApproveService {
  http = inject(BaseHttpService);
  /**
   * 获取审批件列表
   */
  public getDelayCaseApproveList(procInstId: string): Observable<DelayCaseApproveData> {
    return this.http.get<DelayCaseApproveData>(`/outsorc/defer/approve/pre`, { procInstId });
  }

  public submitApproval(payload: ApprovalPayload): Observable<string> {
    return this.http.post<string>(`/outsorc/defer/approve`, payload);
  }

  public submitReject(procInstId: string): Observable<string> {
    return this.http.post<string>(`/outsorc/defer/reject`, procInstId);
  }
}
