import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '@core/services/types';

export interface TemplateAuthItem {
  id: string;
  taskCategoryId: string;
  taskCategoryName?: string;
  taskCategoryNameI18N?: string;
  contentTypeId: string;
  contentTypeName?: string;
  contentTypeNameI18N?: string;
  templateUse?: string;
  templateUseNameI18N?: string;
  templateName?: string;
  templateNameI18N?: string;
}

export interface TemplateAuthDetail {
  id: string;
  taskCategoryId: string;
  contentTypeId: string;
  contentTemplateId?: string | null;
  formatId?: string | null;
}

export interface TemplateAuthOption {
  label: string;
  value: string;
  contentTypeId?: string;
  isxml?: string;
}

export interface TemplateAuthOptionsResponse {
  taskCategories: TemplateAuthOption[];
  contentTypes: TemplateAuthOption[];
  contentTemplates: TemplateAuthOption[];
  formatTemplates: TemplateAuthOption[];
}

export interface TemplateAuthSaveRequest {
  taskCategoryId: string;
  contentTypeId: string;
  contentTemplateId?: string | null;
  formatId?: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class TemplateAuthService {
  http = inject(BaseHttpService);

  public query(param: SearchCommonVO<Partial<TemplateAuthItem>>): Observable<PageInfo<TemplateAuthItem>> {
    return this.http.post('/template-auth/query', param);
  }

  public detail(id: string): Observable<TemplateAuthDetail> {
    return this.http.get(`/template-auth/detail/${encodeURIComponent(String(id))}`);
  }

  public options(): Observable<TemplateAuthOptionsResponse> {
    return this.http.get('/template-auth/options');
  }

  public create(req: TemplateAuthSaveRequest): Observable<void> {
    return this.http.post('/template-auth/create', req, { needSuccessInfo: true });
  }

  public update(id: string, req: TemplateAuthSaveRequest): Observable<void> {
    return this.http.put(`/template-auth/update/${encodeURIComponent(String(id))}`, req, { needSuccessInfo: true });
  }

  public delete(id: string): Observable<void> {
    return this.http.delete(`/template-auth/delete/${encodeURIComponent(String(id))}`, undefined, { needSuccessInfo: true });
  }
}
