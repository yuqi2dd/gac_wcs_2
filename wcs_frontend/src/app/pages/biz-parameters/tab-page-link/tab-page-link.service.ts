import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface SearchCommonVO<T> {
  pageSize: number;
  pageIndex: number;
  filters: T;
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

export interface TabPageLinkRow {
  id: string;
  tabPageCode?: string | null;
  TAB_PAGE_CODE?: string | null;
  typeNameCn: string; // 类型
  typeNameEn: string; // 类型
  positionName?: string | null; // 岗位
  positionNameEn?: string | null; // 岗位
  caseTypeNameCn?: string | null; // 阶段
  caseTypeNameEn?: string | null; // 阶段
  tabPageName: string; // 案件Tab页
  tabPageNameEn: string; // 案件Tab页
  taskCategoryNameCn?: string | null; // 任务队列
  taskCategoryNameEn?: string | null; // 任务队列
  pageOrder: number; // 排序
}

export interface TabPageLinkPreAdd {
  caseTypeList: {
    CASE_TYPE_ID: string | null;
    CASE_TYPE_NAME_CN: string | null;
    CASE_TYPE_NAME_EN: string | null;
  }[];

  tabPageList: {
    TAB_PAGE_CODE: string | null;
    TAB_PAGE_NAME: string | null;
    TAB_PAGE_NAME_EN: string | null;
  }[];

  taskCategoryList: {
    task_category_id: string | null;
    task_category_name_cn: string | null;
  }[];

  positionList: {
    position_id: string | null;
    position_name: string | null;
    position_name_en: string | null;
  }[];
}

export interface TabPageLinkAdd {
  type: string | null;// 类型
  tabPageCode: string | null;// 案件tab页配置
  caseTypeId: string | null;// 阶段
  taskCategoryId: string | null;// 任务队列
  position: string | null;// 岗位
  pageOrder: number | null; // 排序
}

export type PageControl<T> = {
  size: number;
  page: number;
  filters: T
}

@Injectable({ providedIn: 'root' })
export class TabPageLinkService {
  private http = inject(BaseHttpService);
  private fetchUrl = '/wcs/operatetab/tabpagelink';

  public query(params: PageControl<unknown>): Observable<PageResult<TabPageLinkRow>> {
    return this.http.get<PageResult<TabPageLinkRow>>(`${this.fetchUrl}/query`, params);
  }

  public preAdd(): Observable<TabPageLinkPreAdd>{
    return this.http.get(`${this.fetchUrl}/preadd`, { needSuccessInfo: true });
  }
  public create(req: TabPageLinkAdd): Observable<void>{
    return this.http.post(`${this.fetchUrl}/add`, req, { needSuccessInfo: true });
  }

  public delete(id: string): Observable<void> {
      return this.http.post(`${this.fetchUrl}/delete`,  {id}, { needSuccessInfo: true });
  }
}
