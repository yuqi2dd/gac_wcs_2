import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface TabPageLinkQueryResponse {
  items: TabPageLinkRow[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
  caseTypeList?: TabPageLinkSelectOption[];
  tabPageList?: TabPageOption[];
  taskCategoryList?: TabPageLinkSelectOption[];
  positionList?: TabPageLinkSelectOption[];
}

export interface TabPageLinkRow {
  id: string;
  type: string;
  typeNameCn: string;
  typeNameEn: string;
  caseTypeId?: string | null;
  caseTypeNameCn?: string | null;
  caseTypeNameEn?: string | null;
  taskCategoryId?: string | null;
  taskCategoryNameCn?: string | null;
  taskCategoryNameEn?: string | null;
  tabPageCode: string;
  tabPageName: string;
  tabPageNameEn?: string | null;
  positionId?: string | null;
  positionName?: string | null;
  positionNameEn?: string | null;
  isSme?: string | null;
  isSmeNameCn?: string | null;
  isSmeNameEn?: string | null;
  pageOrder?: number | null;
}

export interface TabPageOption {
  tabPageCode: string;
  tabPageName: string;
  tabPageNameEn?: string | null;
  tabPageScript?: string | null;
  tabPageUrl?: string | null;
  tabPageOrder?: number | null;
}

export interface TabPageLinkSelectOption {
  id: string;
  nameCn: string;
  nameEn?: string | null;
}

export interface TabPageLinkPreAdd {
  caseTypeList: TabPageLinkSelectOption[];
  tabPageList: TabPageOption[];
  taskCategoryList: TabPageLinkSelectOption[];
  positionList: TabPageLinkSelectOption[];
}

export interface TabPageLinkAdd {
  id?: string | null;
  type: string | null;
  tabPageCode: string | null;
  caseTypeId?: string | null;
  taskCategoryId?: string | null;
  position?: string | null;
  isSme?: string | null;
  pageOrder?: number | null;
}

export interface TabPageLinkCheckAddResponse {
  ajaxString?: string | null;
}

export interface TabPageLinkSearchParam {
  type?: string | null;
  position?: string | null;
  caseTypeId?: string | null;
  taskCategoryId?: string | null;
  tabPageCode?: string | null;
  isSme?: string | null;
}

export interface PageControl {
  size: number;
  page: number;
  filters?: TabPageLinkSearchParam;
}

@Injectable({ providedIn: 'root' })
export class TabPageLinkService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/wcs/operatetab/tabpagelink';

  query(param: PageControl): Observable<TabPageLinkQueryResponse> {
    const { filters, ...pageParams } = param;
    return this.http.get(`${this.baseUrl}/query`, { ...pageParams, ...(filters || {}) });
  }

  preAdd(): Observable<TabPageLinkPreAdd> {
    return this.http.get(`${this.baseUrl}/preadd`);
  }

  checkAdd(req: TabPageLinkAdd): Observable<TabPageLinkCheckAddResponse> {
    return this.http.get(`${this.baseUrl}/checkadd`, req);
  }

  create(req: TabPageLinkAdd): Observable<void> {
    return this.http.post(`${this.baseUrl}/add`, req, { needSuccessInfo: true });
  }

  update(req: TabPageLinkAdd): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, req, { needSuccessInfo: true });
  }

  delete(id: string): Observable<void> {
    return this.http.post(`${this.baseUrl}/delete`, { id }, { needSuccessInfo: true });
  }
}
