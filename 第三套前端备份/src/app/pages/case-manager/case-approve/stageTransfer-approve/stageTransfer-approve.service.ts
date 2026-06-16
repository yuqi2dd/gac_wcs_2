import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface stageTransferApproveData {
  procInst: procInst;
  stageApplication: stageApplication;
  traceList: traceList[];
}

export interface procInst {
  procInstId: string;
  caseId: string;
  accountId: string;
  applyMan?: string;
  memo?: string;
  status: string;
}

export interface stageApplication {
  currentStage?: string;
  targetStage?: string;
}

export interface traceList {
  nodeDefName?: string;
  userNameCn?: string;
  handleTime?: string;
  comments?: string;
}

export interface ApprovalPayload {
  procInstId: string;
  stage: string;
  Reason: string;
}

@Injectable({
  providedIn: 'root'
})
export class stageTransferApproveService {
  http = inject(BaseHttpService);

  private buildUrl(path: string, params: Record<string, string>): string {
    return `${path}?${new URLSearchParams(params).toString()}`;
  }

  /**
   * 获取审批件列表
   */
  public getStageTransferApproveList(procInstId: string): Observable<stageTransferApproveData> {
    return this.http.get<stageTransferApproveData>(`/stage-transfer/approve/pre`, { procInstId });
  }

  public submitApproval(payload: ApprovalPayload): Observable<string> {
    const url = this.buildUrl('/stage-transfer/approve', {
      procInstId: payload.procInstId,
      stage: payload.stage,
      ApprovalMemo: payload.Reason ?? ''
    });
    return this.http.post<string>(url, {});
  }

  public submitReject(procInstId: string, Reason: string): Observable<string> {
    const url = this.buildUrl('/stage-transfer/reject', {
      procInstId,
      ApprovalMemo: Reason ?? ''
    });
    return this.http.post<string>(url, {});
  }
}
