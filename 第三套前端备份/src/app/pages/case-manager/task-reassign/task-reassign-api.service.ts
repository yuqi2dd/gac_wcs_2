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

export interface TaskCategory {
  taskCategoryId: string;
  taskCategoryNameCn?: string;
  assignMethod?: 'USER' | 'GROUP' | string;
}

export interface ReassignTaskQueryRequest {
  page: number;
  size: number;
  taskCategoryId: string;
  phone?: string;
  customerName?: string;
  customerIdNo?: string;
  occupationType?: string;
  accountId?: string;
  accountNo?: string;
  userId?: string;
  positionId?: string;
  contractStatus?: string;
  ptpResult?: string;
  loanTerms?: number;
  loanAmountMin?: number;
  loanAmountMax?: number;
  unpaidTerms?: number;
  repaymentDay?: string;
  overdueDaysMin?: number;
  overdueDaysMax?: number;
  province?: string;
  city?: string;
  firstOrderField?: string;
  firstSort?: 'asc' | 'desc' | string;
  secondOrderField?: string;
  secondSort?: 'asc' | 'desc' | string;
}

export interface ReassignTaskRow {
  taskId: string;
  accountId?: string | null;
  customerName?: string | null;
  overdueDays?: number | null;
  overdueAmount?: number | null;
  province?: string | null;
  city?: string | null;
  positionId?: string | null;
  userId?: string | null;
  followUpTime?: string | null;
  lastActionCode?: string | null;
  id?: string;
}

export interface ReassignTaskQueryResponse {
  taskCategory?: TaskCategory | null;
  taskList: PageResult<ReassignTaskRow>;
}

export type SelectMode = 'IDS' | 'ALL';

export interface ReassignTaskReassignRequest {
  taskCategoryId: string;
  selectMode: SelectMode;
  taskIds?: string[];
  query?: ReassignTaskQueryRequest;
  targetPositionId: string;
  targetUserId?: string;
}

export interface ReassignTaskReassignResponse {
  total: number;
  success: number;
  failed: number;
  results?: Array<{ taskId: string; success: boolean; message: string }>;
}

@Injectable({ providedIn: 'root' })
export class TaskReassignApiService {
  private http = inject(BaseHttpService);

  query(req: ReassignTaskQueryRequest): Observable<ReassignTaskQueryResponse> {
    return this.http.post<ReassignTaskQueryResponse>('/reassign-task/query', req);
  }

  getPositionsByCategory(taskCategoryId: string): Observable<IdNameView[]> {
    return this.http.get<IdNameView[]>('/reassign-task/get-positions-by-category', { category: taskCategoryId });
  }

  getTaskCategories(): Observable<IdNameView[]> {
    return this.http.get<IdNameView[]>('/reassign-task/query/task-categories');
  }

  getTaskCategory(taskCategoryId: string): Observable<TaskCategory | null> {
    return this.http.get<TaskCategory | null>('/reassign-task/task-category', { taskCategoryId });
  }

  getUsersByPosition(positionId: string): Observable<{ ajaxString?: string }> {
    return this.http.get<{ ajaxString?: string }>('/reassign-task/users/by-position', { positionId });
  }

  reassign(req: ReassignTaskReassignRequest): Observable<ReassignTaskReassignResponse> {
    return this.http.post<ReassignTaskReassignResponse>('/reassign-task/reassign', req);
  }
}
