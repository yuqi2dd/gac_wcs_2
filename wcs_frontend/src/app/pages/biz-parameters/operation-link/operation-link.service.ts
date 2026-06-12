import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../../core/services/http/base-http.service';
import { PageInfo, SearchCommonVO  } from '@app/core/services/types';


interface OperationLinkQueryResponse {
  pager: {
    items: OperationLinkRow[];
      // items: T[];
    total: number;
    page: number;
    size: number;
    pages: number;
    first: boolean;
    last: boolean;
  };
}

export interface PageResult<T> {
  pager: {
    items: T[];
    total: number;
    page: number;
    size: number;
    pages: number;
    first: boolean;
    last: boolean;
  }
}

export interface OperationLinkRow {
  id: string;
  typeNameCn: string | null; // 类型
  typeNameEn: string | null; // 类型
  operateName: string | null; // 功能按钮
  operateNameEn: string | null; // 功能按钮
  caseTypeNameCn?: string | null; // 阶段
  caseTypeNameEn?: string | null; // 阶段
  taskCategoryNameCn?: string | null; // 任务队列
  taskCategoryNameEn?: string | null; // 任务队列
  positionName?: string | null; // 岗位
  positionNameEn?: string | null; // 岗位
  buttonOrder: number; // 排序
}

export interface OperationLinkAdd {
  type: string | null;// 类型
  operateCode: string | null;// 功能按钮
  caseTypeId: string | null;// 阶段
  taskCategoryId: string | null;// 任务队列
  position: string | null;// 岗位
  buttonOrder: number | null; // 排序
}


export type OperationLinkPreAdd = {
  operateList: {
    OPERATE_CODE: string | null;
    OPERATE_NAME: string | null;
    OPERATE_NAME_EN: string | null;
  }[];
  caseTypeList: {
    CASE_TYPE_ID: string | null;
    CASE_TYPE_NAME_CN: string | null;
    CASE_TYPE_NAME_EN: string | null;
  }[];
  taskCategoryList: {
    task_category_id: string | null;
    task_category_name_cn: string | null;
    task_category_name_en: string | null;
  }[];
  positionList: {
    position_id: string | null;
    position_name: string | null;
    position_name_en: string | null;
  }[];
}

export type PageControl<T> = {
  size: number;
  page: number;
  filters: T
}

@Injectable({ providedIn: 'root' })
export class OperationLinkService {
  private http = inject(BaseHttpService);
  private fetchUrl = '/wcs/operatetab/operatelink';

  // public list(params: SearchCommonVO<unknown>): Observable<PageResult<OperationLinkRow>> {
  //   return this.http.post<PageResult<OperationLinkRow>>(`${this.fetchUrl}/query`, params);
  // }

  public query(params: PageControl<unknown>): Observable<PageResult<OperationLinkRow>> {
    return this.http.get<PageResult<OperationLinkRow>>(`${this.fetchUrl}/query`, params);
  }

  public preAdd(): Observable<OperationLinkPreAdd>{
    return this.http.get(`${this.fetchUrl}/preadd`, { needSuccessInfo: true });
  }
  public create(req: OperationLinkAdd): Observable<void>{
    return this.http.post(`${this.fetchUrl}/add`, req, { needSuccessInfo: true });
  }

  public delete(id: string): Observable<void> {
      return this.http.post(`${this.fetchUrl}/delete`,  {id}, { needSuccessInfo: true });
  }
}
