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

export interface TaskQueueTransferQueryRequest {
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

export interface TaskQueueTransferRow {
  taskId: string;
  accountId?: string | null;
  customerName?: string | null;
  overdueDays?: number | null;
  overdueAmount?: number | null;
  city?: string | null;
  positionName?: string | null;
  userNameCn?: string | null;
  followUpTime?: string | null;
  id?: string;
}

export interface TaskQueueTransferQueryResponse {
  taskCategory?: TaskCategory | null;
  taskList: PageResult<TaskQueueTransferRow>;
}

export type SelectMode = 'IDS' | 'ALL';

export interface TaskQueueTransferRequest {
  taskCategoryId: string;
  targetTaskCategoryId: string;
  selectMode: SelectMode;
  taskIds?: string[];
  query?: TaskQueueTransferQueryRequest;
  targetPositionId: string;
  targetUserId?: string;
}
export interface TaskQueueTransferResponse {
  total?: number;
  success?: number;
  failed: number;
}

@Injectable({ providedIn: 'root' })
export class TaskQueueTransferApiService {
  private http = inject(BaseHttpService);

  query(req: TaskQueueTransferQueryRequest): Observable<TaskQueueTransferQueryResponse> {
    return this.http.post<TaskQueueTransferQueryResponse>('/batch-transfer/query', req);
  }

  getPositionsByCategory(taskCategoryId: string): Observable<IdNameView[]> {
    return this.http.get<IdNameView[]>('/batch-transfer/get-positions-by-category', { taskCategoryId: taskCategoryId });
  }

  getTaskCategories(): Observable<IdNameView[]> {
    return this.http.get<IdNameView[]>('/batch-transfer/query/task-categories');
  }

  getTaskCategory(taskCategoryId: string): Observable<TaskCategory | null> {
    return this.http.get<TaskCategory | null>('/batch-transfer/task-category', { taskCategoryId });
  }

  getUsersByPosition(positionId: string): Observable<{ ajaxString?: string }> {
    return this.http.get<{ ajaxString?: string }>('/batch-transfer/users/by-position', { positionId });
  }

  transfer(req: TaskQueueTransferRequest): Observable<TaskQueueTransferResponse> {
    return this.http.post<TaskQueueTransferResponse>('/batch-transfer/transfer', req);
  }
}
