import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface AgentRateApproveData {
  procInst: procInst;
  lastApprove: userList[];
  agent_rate: agentRate[];
  agent_rate_app: agentRateApp[];
  traceList: traceList[];
}

export interface procInst {
  procInstId: string;
  institute?: string;
  applyMan?: string;
  memo?: string;
  status: string;
}

export interface agentRate {
  agent_id: string;
  agent_name: string;
  rate_first?: string | number | null;
  rate_second?: string | number | null;
  rate_third?: string | number | null;
  rate_four?: string | number | null;
  rate_five?: string | number | null;
  rate_six?: string | number | null;
  rate_seven?: string | number | null;
  rate_eight?: string | number | null;
}

export interface agentRateApp {
  agent_id: string;
  agent_name: string;
  rate_first?: string | number | null;
  rate_second?: string | number | null;
  rate_third?: string | number | null;
  rate_four?: string | number | null;
  rate_five?: string | number | null;
  rate_six?: string | number | null;
  rate_seven?: string | number | null;
  rate_eight?: string | number | null;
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

export interface ApprovalPayload {
  parentPositionId: string;
  approver: string;
  procInstId: string;
  Reason: string;
}

@Injectable({
  providedIn: 'root'
})
export class agentRateApproveService {
  http = inject(BaseHttpService);
  /**
   * 获取审批件列表
   */
  public getAgentRateApproveList(procInstId: string): Observable<AgentRateApproveData> {
    return this.http.get<AgentRateApproveData>(`/agent/pre/approve`, { procInstId });
  }

  public checkIsCanceled(procInstId: string): Observable<string> {
    return this.http.get<string>(`/agent/pre/approve/checkIsCancel`, { procInstId });
  }

  public submitApproval(payload: ApprovalPayload): Observable<string> {
    return this.http.post<string>(`/agent/approve`, payload);
  }

  public submitReject(procInstId: string): Observable<string> {
    return this.http.post<string>(`/agent/reject`, procInstId);
  }
}
