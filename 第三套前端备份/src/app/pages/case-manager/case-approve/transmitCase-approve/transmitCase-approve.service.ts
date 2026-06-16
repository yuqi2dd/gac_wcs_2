import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface transmitCaseApproveData {
  procInstId: procInst;
  map: Map;
}

export interface procInst {
  procInstId: string;
  status: string;
}

export interface Map {
  apply_man?: string;
  case_num?: string;
  position_name?: string;
  case_ids?: string;
  case_end_date?: string;
  total_amt?: string;
  avg_overday?: string;
  memo?: string;
}

export interface ApprovalPayload {
  procInstId: string;
  Reason: string;
}

@Injectable({
  providedIn: 'root'
})
export class transmitCaseApproveService {
  http = inject(BaseHttpService);
  /**
   * 获取审批件列表
   */
  public gettransmitCaseApproveList(procInstId: string): Observable<transmitCaseApproveData> {
    return this.http.get<transmitCaseApproveData>(`/transmit-case/approve/pre`, { procInstId });
  }

  public submitApproval(payload: ApprovalPayload): Observable<string> {
    return this.http.post<string>(`/transmit-case/approve`, payload);
  }

  public submitReject(procInstId: string): Observable<string> {
    return this.http.post<string>(`/transmit-case/reject`, procInstId);
  }
}
