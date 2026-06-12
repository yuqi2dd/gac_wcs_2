import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

/**
 * 转阶段预览数据
 */
export interface StageTransferPreviewData {
  userList: Array<{
    userId: string;
    userNameCn: string;
    userNameEn: string;
    employeeNum: string;
    phoneNum: string;
  }>;
  caseId: string;
  taskAssignee: string;
  parentPositionId: string;
  type: string;
  taskId: string;
  caseType: {
    caseTypeId: string;
    caseTypeNameCn: string;
    caseTypeNameEn: string;
  };
  taskCategory: {
    taskCategoryId: string;
    caseTypeId: string;
    taskCategoryNameCn: string;
    taskCategoryNameEn: string;
    hangupFlag: string;
    assignMethod: string;
    assignStrategy: string;
    hand: string;
    isSysCategory: string;
  };
}

/**
 * 转阶段保存请求
 */
export interface StageTransferSaveRequest {
  taskId: string;
  caseId: string;
  parentPositionId: string;
  approver: string;
  currStage: string;
  expectedTo: string;
  comment: string;
}

/**
 * 转阶段保存响应
 */
export interface StageTransferSaveResponse {
  success?: boolean;
  message?: string;
}

@Injectable({
  providedIn: 'root'
})
export class StageTransferApiService extends BaseHttpService {
  /**
   * 获取转阶段预览数据
   */
  getStageTransferPreview(taskId: string, caseId: string): Observable<StageTransferPreviewData> {
    return this.get<StageTransferPreviewData>('/stage-transfer/pre', { taskId, caseId });
  }

  /**
   * 保存转阶段
   */
  saveStageTransfer(request: StageTransferSaveRequest): Observable<StageTransferSaveResponse> {
    return this.post<StageTransferSaveResponse>('/stage-transfer/save', request, { needSuccessInfo: true });
  }
}
