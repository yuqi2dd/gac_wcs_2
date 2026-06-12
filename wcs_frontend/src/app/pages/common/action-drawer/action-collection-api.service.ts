import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

/**
 * 行动记录保存请求
 *
 * 字段命名按后端接口约定（snake/camel混用）保持不动。
 */
export interface ActionCollectionSaveRequest {
  caseId: string;
  taskId?: string;
  custidnbr?: string;
  /** submitAndNext 时传 getNextTask */
  type?: string;
  collectionCode1: string;
  collectionCode2: string;
  linkMan: string;
  linkMethod: string;
  notifyDate: string;
  memo?: string;
  rownum?: number;
  ptpAmount?: number | null;
  ptpDate?: string | null;
}

/**
 * 行动记录保存响应
 */
export interface ActionCollectionSaveResponse {
  redirect: string | null;
  result?: string;
  rownum?: number;
  taskCategoryId?: string | null;
  taskId?: string | null;
  caseType?: string | null;
  taskQueue?: string | null;
}

/**
 * /task/manager/query 请求
 */
export interface TaskManagerQueryRequest {
  caseId: string;
  taskId: string;
  taskCategoryId: string;
  rownum: string | number;
  portfolioType: string | null;
  taskQueue: string | null;
  queryType: 'taskManagerQuery';
}

export interface OperateItem {
  operateCode: string;
  operateName?: string;
  operateNameEn?: string;
  operateScript?: string | null;
  buttonIcon?: string;
}

export interface TaskManagerTabPageItem {
  tabPageCode: string;
  tabPageName?: string;
  tabPageNameEn?: string;
  tabPageScript?: string;
  tabPageUrl?: string;
  tabPageOrder?: number;
}

export interface TaskManagerQueryResponse {
  collectionCodes1?: Array<{ id: string; value: string }>;
  collectionCodes2?: Array<{
    actioncode2?: string;
    appointday?: string;
    name?: string;
    ptpamount?: string;
    id: string;
    collectioncomment?: string;
    timeunit?: string;
    value?: string;
  }>;
  linkMan?: Array<{ id: string; desc_en: string; value: string; desc_local: string }>;
  linkMethod?: Array<{ id: string; desc_en: string; value: string; desc_local: string }>;
  operateList?: OperateItem[];
  tabPageList?: TaskManagerTabPageItem[];
  caseId?: string;
  accountId?: string;
  custidnbr?: string;
  rownum?: number;
  bdate?: string;
  businessDate?: string;
  manualTaskFlag?: string;
  task?: { taskId?: string; taskCategoryId?: string };
  taskCategoryId?: string;
  taskId?: string;
  taskQueue?: string | null;
  taskCategory?: { taskCategoryId?: string; caseTypeId?: string };
}

/**
 * /cust-collection/skip 请求
 */
export interface CustCollectionSkipRequest {
  caseId: string;
  taskId: string;
  collectionCode: string | null;
  notifyDate: string;
  accountId: string;
  rownum: number;
  redirect: string | null;
  type: 'getNextTask';
  taskCategoryId: string;
  taskQueue: string | null;
}

/**
 * /cust-collection/skip 响应
 */
export interface CustCollectionSkipResponse {
  redirect: string | null;
  result?: string;
  rownum?: number;
  taskCategoryId?: string | null;
  taskId?: string | null;
  caseType?: string | null;
  taskQueue?: string | null;
}

/**
 * /task/manager/close/manual 请求
 */
export interface TaskManagerCloseManualRequest {
  taskCategoryId: string;
  taskId: string;
}

/**
 * /task/manager/close/manual 响应
 */
export interface TaskManagerCloseManualResponse {
  assignRuleTaskCategoryId?: string;
  redirect?: string | null;
  taskCategoryId?: string;
}

@Injectable({
  providedIn: 'root'
})
export class ActionCollectionApiService extends BaseHttpService {
  /**
   * 行动记录页面初始化/查询（用于渲染表单选项等）
   */
  queryTaskManager(request: TaskManagerQueryRequest): Observable<TaskManagerQueryResponse> {
    return this.post<TaskManagerQueryResponse>('/task/manager/query', request);
  }

  /**
   * 保存行动记录
   */
  saveActionCollection(request: ActionCollectionSaveRequest): Observable<ActionCollectionSaveResponse> {
    return this.post<ActionCollectionSaveResponse>('/cust-collection/save', request, { needSuccessInfo: true, successMsg: '行动记录保存成功' });
  }

  /**
   * 跳过当前任务并取下一任务
   */
  skipAndGetNextTask(request: CustCollectionSkipRequest): Observable<CustCollectionSkipResponse> {
    return this.post<CustCollectionSkipResponse>('/cust-collection/skip', request);
  }

  /**
   * 关闭人工任务
   */
  closeManualTask(request: TaskManagerCloseManualRequest): Observable<TaskManagerCloseManualResponse> {
    return this.post<TaskManagerCloseManualResponse>('/task/manager/close/manual', request);
  }
}
