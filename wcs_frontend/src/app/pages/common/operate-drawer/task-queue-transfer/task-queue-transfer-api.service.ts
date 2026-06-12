import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

/**
 * 任务队列信息
 */
export interface TaskCategory {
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

/**
 * 转队列预览数据
 */
export interface TaskQueueTransferPreviewData {
  caseId: string;
  categoryList: TaskCategory[];
  taskId: string;
}

/**
 * 转队列保存请求
 */
export interface TaskQueueTransferSaveRequest {
  taskId: string;
  caseId: string;
  taskCategoryId: string;
  positionId?: string;
  userId?: string;
}

/**
 * 转队列保存响应
 */
export interface TaskQueueTransferSaveResponse {
  success?: boolean;
  message?: string;
}

/**
 * 岗位/用户响应数据
 */
export interface AjaxStringResponse {
  ajaxString: string;
}

@Injectable({
  providedIn: 'root'
})
export class TaskQueueTransferApiService extends BaseHttpService {
  /**
   * 获取转队列预览数据
   */
  getTaskQueueTransferPreview(taskId: string, caseId: string, taskCategoryId: string): Observable<TaskQueueTransferPreviewData> {
    return this.get<TaskQueueTransferPreviewData>('/task/manager/pre-transfer', { taskId, caseId, taskCategoryId });
  }

  /**
   * 根据任务队列获取岗位列表
   */
  getPositionsByCategory(targetCategoryId: string): Observable<AjaxStringResponse> {
    return this.get<AjaxStringResponse>('/positions/by-category', { targetCategoryId });
  }

  /**
   * 根据岗位获取用户列表
   */
  getUsersByPosition(positionId: string): Observable<AjaxStringResponse> {
    return this.get<AjaxStringResponse>('/users/by-position', { positionId });
  }

  /**
   * 保存转队列
   */
  saveTaskQueueTransfer(request: TaskQueueTransferSaveRequest): Observable<TaskQueueTransferSaveResponse> {
    return this.post<TaskQueueTransferSaveResponse>('/task/manager/transfer', request, { needSuccessInfo: true });
  }
}
