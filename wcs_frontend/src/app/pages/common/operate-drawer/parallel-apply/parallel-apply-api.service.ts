import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface AjaxStringResponse {
  ajaxString: string;
}

export interface ParallelApplyUser {
  userId: string;
  userNameCn?: string;
  userNameEn?: string;
  employeeNum?: string;
  phoneNum?: string;
  [key: string]: any;
}

export interface ParallelApplyTaskCategory {
  taskCategoryId: string;
  caseTypeId: string;
  taskCategoryNameCn: string;
  taskCategoryNameEn: string;
  hangupFlag: string;
  assignMethod: string;
  assignStrategy: string;
  hand: string;
  isSysCategory: string;
  assignUrl?: string | null;
  contentTemplates?: any[];
  caseDeadEndDate?: string | null;
}

export interface ParallelApplyPreviewData {
  userList: ParallelApplyUser[];
  litigcoll: string;
  caseTypeIds: string;
  caseId: string;
  taskAssignee: string;
  type: string;
  taskId: string;
  caseTypes: string;
  taskCategory: ParallelApplyTaskCategory;
  phonecoll?: string;
  fieldcoll?: string;
}

export interface ParallelApplySaveRequest {
  selCategory: string;
  selPosition: string;
  selUser: string;
  caseId: string;
  parallel: string;
  comment?: string;
  taskId: string;
}

export interface ParallelApplySaveResponse {
  type?: string;
}

@Injectable({
  providedIn: 'root'
})
export class ParallelApplyApiService extends BaseHttpService {
  getParallelApplyPreview(caseId: string, taskId: string): Observable<ParallelApplyPreviewData> {
    return this.get<ParallelApplyPreviewData>('/task/manager/pre/parallel', { caseId, taskId });
  }

  saveParallelApply(request: ParallelApplySaveRequest): Observable<ParallelApplySaveResponse> {
    return this.post<ParallelApplySaveResponse>('/task/manager/parallel', request, {
      needSuccessInfo: true,
      successMsg: '并行催收申请成功'
    });
  }

  refreshCategory(stage: string): Observable<AjaxStringResponse> {
    return this.get<AjaxStringResponse>('/task/manager/refresh-parallel-data', { type: 'CAT', stage });
  }

  getPositionsByCategory(taskCategoryId: string): Observable<AjaxStringResponse> {
    return this.get<AjaxStringResponse>('/batch-transfer/get-positions-by-category', { taskCategoryId });
  }

  getUsersByPosition(positionId: string): Observable<AjaxStringResponse> {
    return this.get<AjaxStringResponse>('/batch-transfer/users/by-position', { positionId });
  }
}
