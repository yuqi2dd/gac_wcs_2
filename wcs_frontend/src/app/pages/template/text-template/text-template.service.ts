import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '@core/services/types';

export interface TemplateItem {
  contentTemplateId: string;
  contentTemplateName: string;
  contentTemplateNameI18N?: string | null;
  contentTemplateNameEn?: string | null;
  contentTypeId: string;
  contentTypeName?: string | null;
  contentTypeNameI18N?: string | null;
  msgTmpCode?: string | null;
  contentTemplateDocument?: string | null;
  contentTemplateDocumentEn?: string | null;
}

export interface TemplateQueryParams {
  contentTemplateId?: string;
  contentTemplateName?: string;
  contentTypeId?: string;
  msgTmpCode?: string;
}

export interface TemplateOption {
  value: string;
  label: string;
}

export interface TemplateOptionsResponse {
  contentTypes: TemplateOption[];
  placeholders: TemplateOption[];
}

export interface TemplateCreateRequest {
  contentTemplateId: string;
  contentTemplateName: string;
  contentTemplateNameEn?: string | null;
  contentTypeId: string;
  msgTmpCode?: string | null;
  contentTemplateDocument: string;
  contentTemplateDocumentEn?: string | null;
}

export interface TemplateUpdateRequest {
  contentTemplateName: string;
  contentTemplateNameEn?: string | null;
  contentTypeId: string;
  msgTmpCode?: string | null;
  contentTemplateDocument: string;
  contentTemplateDocumentEn?: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class TextTemplateService {
  private http = inject(BaseHttpService);

  query(params: SearchCommonVO<TemplateQueryParams>): Observable<PageInfo<TemplateItem>> {
    return this.http.post('/template/query', params);
  }

  detail(contentTemplateId: string): Observable<TemplateItem> {
    return this.http.get(`/template/detail/${encodeURIComponent(contentTemplateId)}`);
  }

  create(req: TemplateCreateRequest): Observable<void> {
    return this.http.post('/template/create', req, { needSuccessInfo: true });
  }

  update(contentTemplateId: string, req: TemplateUpdateRequest): Observable<void> {
    return this.http.put(`/template/update/${encodeURIComponent(contentTemplateId)}`, req, { needSuccessInfo: true });
  }

  delete(contentTemplateId: string): Observable<void> {
    return this.http.delete(`/template/delete/${encodeURIComponent(contentTemplateId)}`, undefined, { needSuccessInfo: true });
  }

  options(): Observable<TemplateOptionsResponse> {
    return this.http.get('/template/options');
  }
}
