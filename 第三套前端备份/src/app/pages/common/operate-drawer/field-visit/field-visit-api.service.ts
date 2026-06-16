import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

/**
 * 外访记录接口响应数据
 */
export interface FieldVisitPreviewData {
  totalOdAmt: number;
  caseDuePhase: string;
  overdueDD: number;
  customerName: string;
  collector: string;
}

/**
 * 外访记录保存响应数据
 */
export interface FieldVisitSaveResponse {
  success: boolean;
  message?: string;
}

@Injectable({
  providedIn: 'root'
})
export class FieldVisitApiService extends BaseHttpService {
  /**
   * 获取外访记录预览数据
   */
  getFieldVisitPreview(caseId: string, taskId?: string): Observable<FieldVisitPreviewData> {
    const params: any = { caseId };
    if (taskId) {
      params.taskId = taskId;
    }
    return this.get<FieldVisitPreviewData>('/outbound', params);
  }

  /**
   * 保存外访记录
   */
  saveFieldVisit(params: {
    caseId: string;
    addressType: string;
    visitAddress: string;
    visitObj: string;
    visitorOne: string;
    visitorTwo?: string;
    visitStartTime: string;
    visitEndTime: string;
    visitorResult: string;
    visitorContent?: string;
    taskId?: string;
  }): Observable<FieldVisitSaveResponse> {
    return this.post<FieldVisitSaveResponse>('/outbound/save', params, { needSuccessInfo: true });
  }
}
