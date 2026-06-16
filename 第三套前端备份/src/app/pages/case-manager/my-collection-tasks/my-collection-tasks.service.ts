import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { BaseHttpService } from '../../../core/services/http/base-http.service';

export interface SearchCommonVO<T> {
  userId: string | number;
  positionId: string;
  size: number;
  page: number;
  filters: T;
}

export interface MyCollectionTaskFilters {
  taskCategoryId?: string;
  userGroupMode?: string;
  firstOrderField?: string;
  firstSort?: string;
  secondOrderField?: string;
  secondSort?: string;
  bpName?: string;
  accountId?: string;
  NoFollowUpDays?: string;
  createTime?: string;
  actionCode?: string;
  handleStatus?: string;
  taskCategorySelected?: string;
}

export interface MyCollectionTasksData {
  taskList: PageResult<CaseQueryData>;
  taskCategoryList: Array<{ taskCategoryId: string }>;
  firstOrder: string;
  firstSort: string;
  secondOrder: string;
  secondSort: string;
  rownumTaskList: RownumTask[];
  type: string;
  userGroupMode: string;
}

export interface ClaimNewTaskData extends MyCollectionTasksData {
  status: string;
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

export interface RownumTask {
  rownum: number;
  taskId: string;
}

export interface CaseQueryData {
  rownum?: number | null;
  customer_name?: string | null;
  taskId?: string | null;
  taskCategoryId?: string | null;
  caseId?: string | null;
  statusID?: string | null;
  totalODDays?: number | null;
  NoFollowUpDays?: number | null;
  totalODAmt?: number | null;
  dealerName?: string | null;
  appointTime?: string | null;
  userId?: string | null;
  taskType?: string | null;
  lstActionTime?: string | null;
  NonreceivablePrin?: number | null;
  createTime?: string | null;
  KPTPFlag?: string | null;
  accountId?: string | null;
  priority?: number | null;
  isOverAppointDate?: string | null;
  isNotHandle?: string | null;
  caseDeadEndDate?: string | null;
  '@rowno := 0'?: number | null;
}

export interface TaskCategoryItem {
  name: string;
  id: string;
}

@Injectable({
  providedIn: 'root'
})
export class CollectionQueryService {
  http = inject(BaseHttpService);

  /**
   * 认领一个新任务
   * 后端会返回一条新的任务数据
   * @returns 返回一个包含新任务数据的 Observable
   */
  public claimNewTask(params: NzSafeAny): Observable<ClaimNewTaskData> {
    return this.http.post<ClaimNewTaskData>('/task/manager/claim', params);
  }

  /**
   * 获取案件查询列表
   */
  public getMyCollectionTaskQueryList(params: SearchCommonVO<MyCollectionTaskFilters>): Observable<MyCollectionTasksData> {
    return this.http.post<MyCollectionTasksData>('/task/manager/list', params);
  }

  /** 查询任务队列下拉选项（独立接口） */
  public getTaskCategories(): Observable<TaskCategoryItem[]> {
    return this.http.get<TaskCategoryItem[]>('/batch-transfer/task-category/query');
  }
}
