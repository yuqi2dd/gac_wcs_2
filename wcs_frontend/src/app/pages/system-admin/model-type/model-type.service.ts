import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../../core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '../../../core/services/types';

export interface SystemModelType {
  modelTypeId: string;
  modeltypeName?: string | null;
  modeltypeNameEn?: string | null;
  modeltypeNameI18N?: string | null;
  isvalid?: string | null;
  icon?: string | null;
  sort?: number | null;
}

export interface ModelTypeOption {
  modelTypeId: string;
  modeltypeName?: string | null;
  modeltypeNameEn?: string | null;
  modeltypeNameI18N?: string | null;
}

export type ModelTypeCreateRequest = SystemModelType;
export type ModelTypeUpdateRequest = Omit<SystemModelType, 'modelTypeId' | 'modeltypeNameI18N'>;

@Injectable({
  providedIn: 'root'
})
export class SystemModelTypeService {
  private http = inject(BaseHttpService);

  query(param: SearchCommonVO<Partial<SystemModelType>>): Observable<PageInfo<SystemModelType>> {
    return this.http.post('/model-type/query', param);
  }

  getDetail(modelTypeId: string): Observable<SystemModelType> {
    return this.http.get(`/model-type/detail/${encodeURIComponent(modelTypeId)}`);
  }

  getOptions(): Observable<ModelTypeOption[]> {
    return this.http.get('/model-type/options');
  }

  create(req: ModelTypeCreateRequest): Observable<void> {
    return this.http.post('/model-type/create', req, { needSuccessInfo: true });
  }

  update(modelTypeId: string, req: ModelTypeUpdateRequest): Observable<void> {
    return this.http.put(`/model-type/update/${encodeURIComponent(modelTypeId)}`, req, { needSuccessInfo: true });
  }

  delete(modelTypeId: string): Observable<void> {
    return this.http.delete(`/model-type/delete/${encodeURIComponent(modelTypeId)}`, undefined, { needSuccessInfo: true });
  }
}
