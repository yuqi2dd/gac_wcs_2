import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../../core/services/http/base-http.service';

export interface CaseApproveListApiResponse {
  procDefMap: Record<string, ProcDef>;
  taskList: PageResult<CaseApproveData>;
}

export interface ProcDef {
  procDefKey: string;
  procDefNameCn: string;
  procDefNameEn: string;
  procDefDesc: string;
  approveUrl: string;
  nodeList: ProcNode[];
}

export interface ProcNode {
  nodeDefKey: string;
  nodeDefNameCn: string;
  nodeDefNameEn: string;
  nodeSort: number;
  nodeDefDesc: string;
  nodePrivilege: unknown;
  apprPositionId: string | null;
  apprUserId: string | null;
}

export interface PageResult<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface CaseApproveData {
  proc_inst_id: string;
  proc_def_key?: string | null;
  curr_node_def_key?: string | null;
  title?: string | null;
  case_id?: string | null;
  account_id?: string | null;
  current_user_id?: string | null;
  status?: string | null;
  create_date?: string | null;
  apply_man?: string | null;
  last_approve_date?: string | null;
  current_position?: string | null;
  memo?: string | null;
  institute?: string | null;
  user_name_cn?: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class CaseApproveService {
  http = inject(BaseHttpService);
  /**
   * 获取审批件列表
   */
  public getCaseApproveList(pageNo: number, pageSize: number): Observable<CaseApproveListApiResponse> {
    return this.http.get<CaseApproveListApiResponse>(`/process/query`, { pageNo, pageSize });
  }
}
