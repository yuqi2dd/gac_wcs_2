import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface ProcessNode {
  nodeDefKey: string;
  nodeDefNameCn?: string | null;
  nodeDefNameEn?: string | null;
  nodeSort?: number | null;
  nodeDefDesc?: string | null;
  nodePrivilege?: string | null;
  apprPositionId?: string | null;
  apprUserId?: string | null;
}

export interface ProcessDefinition {
  procDefKey: string;
  procDefNameCn?: string | null;
  procDefNameEn?: string | null;
  nodeList: ProcessNode[];
}

export interface ProcessNodeCreateRequest {
  procDefKey: string;
  nodeDefKey: string;
  nodeDefNameCn?: string | null;
  nodeDefNameEn?: string | null;
  nodeDefDesc?: string | null;
}

export interface ProcessNodePrivilegeUpdateRequest {
  apprPositionId: string;
  apprUserId?: string | null;
}

export interface ProcessPositionOption {
  positionId: string;
  positionName: string;
}

export interface ProcessUserOption {
  userId: string;
  userNameCn: string;
}

@Injectable({
  providedIn: 'root'
})
export class ProcessDefinitionService {
  private http = inject(BaseHttpService);

  query(): Observable<ProcessDefinition[]> {
    return this.http.get('/process-definition/query');
  }

  createNode(req: ProcessNodeCreateRequest): Observable<void> {
    return this.http.post('/process-definition/node/create', req, { needSuccessInfo: true });
  }

  deleteNode(nodeDefKey: string): Observable<void> {
    return this.http.delete(`/process-definition/node/delete/${encodeURIComponent(nodeDefKey)}`, undefined, { needSuccessInfo: true });
  }

  updateNodePrivilege(nodeDefKey: string, req: ProcessNodePrivilegeUpdateRequest): Observable<void> {
    return this.http.put(`/process-definition/node/privilege/${encodeURIComponent(nodeDefKey)}`, req, { needSuccessInfo: true });
  }

  positionOptions(): Observable<ProcessPositionOption[]> {
    return this.http.get('/process-definition/position-options');
  }

  userOptions(positionId: string): Observable<ProcessUserOption[]> {
    return this.http.get(`/process-definition/user-options/${encodeURIComponent(positionId)}`);
  }
}
