import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface CaseTypeQueryResponse {
  items: CaseType[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface CaseType {
  id?: string;
  caseTypeId: string;
  caseTypeNameCn: string;
  caseTypeNameEn?: string | null;
}

export interface CaseTypePreUpdate {
  caseType: CaseType;
}

export interface CaseTypeSearchParam {
  caseTypeId?: string | null;
  caseTypeNameCn?: string | null;
  caseTypeNameEn?: string | null;
}

export interface PageControl {
  size: number;
  page: number;
  filters?: CaseTypeSearchParam;
}

/**
 * 案件类型配置接口服务，封装列表、详情、新增、编辑和删除请求。
 */
@Injectable({
  providedIn: 'root'
})
export class CaseTypeService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/wcs/task/casetype';

  query(param: PageControl): Observable<CaseTypeQueryResponse> {
    const { filters, ...pageParams } = param;
    return this.http.get(`${this.baseUrl}/query`, { ...pageParams, ...(filters || {}) });
  }

  getDetail(caseTypeId: string): Observable<CaseType> {
    return this.http.get(`${this.baseUrl}/viewdetail`, { caseTypeId });
  }

  preAdd(): Observable<void> {
    return this.http.get(`${this.baseUrl}/preadd`);
  }

  preUpdate(caseTypeId: string): Observable<CaseTypePreUpdate> {
    return this.http.get(`${this.baseUrl}/preupdate`, { caseTypeId });
  }

  create(req: CaseType): Observable<void> {
    return this.http.post(`${this.baseUrl}/add`, req, { needSuccessInfo: true });
  }

  update(req: CaseType): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, req, { needSuccessInfo: true });
  }

  delete(caseTypeId: string): Observable<void> {
    return this.http.delete(`${this.baseUrl}/remove/${encodeURIComponent(caseTypeId)}`, undefined, { needSuccessInfo: true });
  }
}
