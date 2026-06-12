import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface PageResult<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface IdNameView {
  id: string;
  name: string;
}

export interface EntrustmentTaskQueryRequest {
  page: number;
  size: number;
  taskCategoryId?: string;
  phone?: string;
  customerName?: string;
  customerIdNo?: string;
  accountId?: string;
  accountNo?: string;
  overdueDaysMin?: number;
  overdueDaysMax?: number;
  isEntrustment?: 'Y' | 'N' | string;
  mandataryUser?: string;
}

export interface EntrustmentTaskRow {
  taskId: string;
  caseId?: string | null;
  accountId?: string | null;
  customerName?: string | null;
  customerIdNo?: string | null;
  phone?: string | null;
  overdueDays?: number | null;
  stateNme?: string | null;
  cityNme?: string | null;
  taskCategoryId?: string | null;
  taskCategoryName?: string | null;
  userId?: string | null;
  positionId?: string | null;
  isEntrustment?: string | null;
  mandataryUser?: string | null;
  id?: string;
}

export interface EntrustmentTaskQueryResponse {
  taskList: PageResult<EntrustmentTaskRow>;
}

export interface SaveEntrustmentRequest {
  taskIds: string[];
  targetPositionId: string;
  targetUserIds: string[];
  days: number;
  remark?: string;
}

export interface BatchResultResponse {
  total: number;
  success: number;
  failed: number;
  results?: Array<{ taskId: string; success: boolean; message: string }>;
}

@Injectable({ providedIn: 'root' })
export class CaseEntrustmentSettingApiService {
  private http = inject(BaseHttpService);

  query(req: EntrustmentTaskQueryRequest): Observable<EntrustmentTaskQueryResponse> {
    return this.http.post<EntrustmentTaskQueryResponse>('/case-entrustment-setting/query', req);
  }

  getTaskCategories(): Observable<IdNameView[]> {
    return this.http.get<IdNameView[]>('/case-entrustment-setting/query/task-categories');
  }

  getPositionsByCategory(taskCategoryId?: string): Observable<IdNameView[]> {
    const params = taskCategoryId ? { taskCategoryId } : undefined;
    return this.http.get<IdNameView[]>('/case-entrustment-setting/positions', params);
  }

  getUsersByPosition(positionId: string): Observable<{ ajaxString?: string }> {
    return this.http.get<{ ajaxString?: string }>('/case-entrustment-setting/users/by-position', { positionId });
  }

  saveEntrustment(req: SaveEntrustmentRequest): Observable<BatchResultResponse> {
    return this.http.post<BatchResultResponse>('/case-entrustment-setting/save', req);
  }

  cancelEntrustment(taskIds: string[]): Observable<BatchResultResponse> {
    return this.http.post<BatchResultResponse>('/case-entrustment-setting/cancel', { taskIds });
  }
}
