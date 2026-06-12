import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface CollectionQueDefineQueryResponse {
  items: CollectionQueDefine[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface CollectionQueDefine {
  id?: string;
  taskCategoryId: string;
  caseTypeId: string;
  taskCategoryNameCn: string;
  taskCategoryNameEn?: string | null;
  hangupFlag?: string | null;
  assignMethod?: string | null;
  assignStrategy?: string | null;
  hand?: string | null;
  isSysCategory?: string | null;
}

export interface TaskCaseTypeOption {
  caseTypeId: string;
  caseTypeNameCn: string;
  caseTypeNameEn?: string | null;
}

export interface CollectionQueDefinePreUpdate {
  caseTypeList: TaskCaseTypeOption[];
  taskCategory: CollectionQueDefine;
}

export interface CollectionQueDefinePreAdd {
  caseTypeList: TaskCaseTypeOption[];
}

export interface CollectionQueDefineDetail {
  taskCategory: CollectionQueDefine;
  caseType?: TaskCaseTypeOption | null;
}

export interface CollectionQueDefineSearchParam {
  taskCategoryId?: string | null;
  caseTypeId?: string | null;
  taskCategoryNameCn?: string | null;
  taskCategoryNameEn?: string | null;
  hangupFlag?: string | null;
  isSysCategory?: string | null;
}

export interface PageControl {
  size: number;
  page: number;
  filters?: CollectionQueDefineSearchParam;
}

/**
 * 任务类型配置接口服务，封装列表、详情、新增、编辑和删除请求。
 */
@Injectable({
  providedIn: 'root'
})
export class CollectionQueDefineService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/wcs/task/taskcategory';

  /** 查询任务类型列表。 */
  query(param: PageControl): Observable<CollectionQueDefineQueryResponse> {
    const { filters, ...pageParams } = param;
    return this.http.get(`${this.baseUrl}/query`, { ...pageParams, ...(filters || {}) });
  }

  /** 查询任务类型详情。 */
  getDetail(taskCategoryId: string): Observable<CollectionQueDefineDetail> {
    return this.http.get(`${this.baseUrl}/viewdetail`, { taskCategoryId });
  }

  /** 获取新增表单下拉数据。 */
  preAdd(): Observable<CollectionQueDefinePreAdd> {
    return this.http.get(`${this.baseUrl}/preadd`);
  }

  /** 获取编辑表单下拉数据和当前记录。 */
  preUpdate(taskCategoryId: string): Observable<CollectionQueDefinePreUpdate> {
    return this.http.get(`${this.baseUrl}/preupdate`, { taskCategoryId });
  }

  /** 新增任务类型。 */
  create(req: CollectionQueDefine): Observable<void> {
    return this.http.post(`${this.baseUrl}/add`, req, { needSuccessInfo: true });
  }

  /** 更新任务类型。 */
  update(req: CollectionQueDefine): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, req, { needSuccessInfo: true });
  }

  /** 删除任务类型。 */
  delete(taskCategoryId: string): Observable<void> {
    return this.http.delete(`${this.baseUrl}/remove/${encodeURIComponent(taskCategoryId)}`, undefined, { needSuccessInfo: true });
  }
}
