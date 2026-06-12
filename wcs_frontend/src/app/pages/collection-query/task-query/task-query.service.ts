import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface TaskQueryRequest<T> {
  userId: string | number;
  positionId: string;
  size: number;
  page: number;
  filters: T;
}

export interface TaskQueryFilters {
  customName?: string;
  accountId?: string;
  ptpResult?: string;
  taskStatus?: string;
  overdueDD?: number | string;
  overdueDD1?: number | string;
  taskCategoryId?: string;
  Collector?: string;
  paymentDD?: string;
  financialProductNme?: string;
  firstOrderField?: string;
  firstSort?: string;
  secondOrderField?: string;
  secondSort?: string;
  /** Feature 14: PTP 日期范围搜索 — 开始日期 (yyyy-MM-dd) */
  ptpDateFrom?: string;
  /** Feature 14: PTP 日期范围搜索 — 结束日期 (yyyy-MM-dd) */
  ptpDateTo?: string;
}

export interface TaskQueryRow {
  id?: string;
  taskId?: string | null;
  taskCategoryId?: string | null;
  caseId?: string | null;
  accountId?: string | null;
  customerName?: string | null;
  createTime?: string | null;
  overdueDD?: number | null;
  appointDate?: string | null;
  ptpResult?: string | null;
  priority?: number | null;
  lastCollectionCode?: string | null;
  lastUpdateTime?: string | null;
  status?: string | null;
  handler?: string | null;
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

export interface TaskQueryResponse {
  taskList: PageResult<TaskQueryRow>;
  taskCategoryList: Array<{ taskCategoryId: string }>;
  firstOrder: string;
  firstSort: string;
  secondOrder: string;
  secondSort: string;
  rownumTaskList: Array<{ rownum: number; taskId: string }>;
  type: string;
  userGroupMode: string;
}

@Injectable({
  providedIn: 'root'
})
export class TaskQueryService {
  private http = inject(BaseHttpService);

  query(params: TaskQueryRequest<TaskQueryFilters>): Observable<TaskQueryResponse> {
    return this.http.post<TaskQueryResponse>('/taskquery/list', params);
  }

  export(params: TaskQueryRequest<TaskQueryFilters>): Observable<Blob> {
    return this.http.downLoadWithBlob('/taskquery/export', params, {
      needSuccessInfo: false
    });
  }
}
