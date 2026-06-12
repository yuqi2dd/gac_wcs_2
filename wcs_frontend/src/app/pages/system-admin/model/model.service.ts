import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../../core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '../../../core/services/types';

export interface SystemModel {
  modelId: string;
  modelTypeId?: string | null;
  modelTypeName?: string | null;
  modelTypeNameEn?: string | null;
  modelTypeNameI18N?: string | null;
  modelName?: string | null;
  modelNameEng?: string | null;
  modelUrl?: string | null;
  modelKey?: string | null;
  icon?: string | null;
  sort?: number | null;
}

export type ModelCreateRequest = Omit<SystemModel, 'modelTypeName' | 'modelTypeNameEn' | 'modelTypeNameI18N'>;
export type ModelUpdateRequest = Omit<SystemModel, 'modelId' | 'modelTypeName' | 'modelTypeNameEn' | 'modelTypeNameI18N'>;

@Injectable({
  providedIn: 'root'
})
export class SystemModelService {
  private http = inject(BaseHttpService);

  query(param: SearchCommonVO<Partial<SystemModel>>): Observable<PageInfo<SystemModel>> {
    return this.http.post('/model/query', param);
  }

  getDetail(modelId: string): Observable<SystemModel> {
    return this.http.get(`/model/detail/${encodeURIComponent(modelId)}`);
  }

  create(req: ModelCreateRequest): Observable<void> {
    return this.http.post('/model/create', req, { needSuccessInfo: true });
  }

  update(modelId: string, req: ModelUpdateRequest): Observable<void> {
    return this.http.put(`/model/update/${encodeURIComponent(modelId)}`, req, { needSuccessInfo: true });
  }

  delete(modelId: string): Observable<void> {
    return this.http.delete(`/model/delete/${encodeURIComponent(modelId)}`, undefined, { needSuccessInfo: true });
  }
}
