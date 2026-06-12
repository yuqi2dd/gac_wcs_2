import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../../core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '../../../core/services/types';

export interface SystemParam {
  orgId: string;
  taskTypeId: string;
  paramName: string;
  paramValue?: string | null;
  paramDesc?: string | null;
  paramDescEn?: string | null;
  paramDescI18N?: string | null;
  isvalid?: string | null;
  updateDate?: string | null;
}

export interface SystemParamOption {
  value: string;
  label: string;
}

export interface SystemParamOptions {
  orgForParam: SystemParamOption[];
  taskTypeForParam: SystemParamOption[];
  yesOrNo: SystemParamOption[];
}

export type SystemParamCreateRequest = Omit<SystemParam, 'paramDescI18N' | 'updateDate'>;
export type SystemParamUpdateRequest = Omit<SystemParam, 'orgId' | 'taskTypeId' | 'paramName' | 'paramDescI18N' | 'updateDate'>;

@Injectable({
  providedIn: 'root'
})
export class SystemParamService {
  private http = inject(BaseHttpService);

  query(param: SearchCommonVO<Partial<SystemParam>>): Observable<PageInfo<SystemParam>> {
    return this.http.post('/system-param/query', param);
  }

  getDetail(orgId: string, taskTypeId: string, paramName: string): Observable<SystemParam> {
    return this.http.get(`/system-param/detail/${encodeURIComponent(orgId)}/${encodeURIComponent(taskTypeId)}/${encodeURIComponent(paramName)}`);
  }

  create(req: SystemParamCreateRequest): Observable<void> {
    return this.http.post('/system-param/create', req, { needSuccessInfo: true });
  }

  update(orgId: string, taskTypeId: string, paramName: string, req: SystemParamUpdateRequest): Observable<void> {
    return this.http.put(`/system-param/update/${encodeURIComponent(orgId)}/${encodeURIComponent(taskTypeId)}/${encodeURIComponent(paramName)}`, req, { needSuccessInfo: true });
  }

  delete(orgId: string, taskTypeId: string, paramName: string): Observable<void> {
    return this.http.delete(`/system-param/delete/${encodeURIComponent(orgId)}/${encodeURIComponent(taskTypeId)}/${encodeURIComponent(paramName)}`, undefined, {
      needSuccessInfo: true
    });
  }

  options(): Observable<SystemParamOptions> {
    return this.http.get('/system-param/options');
  }
}
