import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface OutboundPhoneRow {
  sapId: string;
  phoneNo: string;
  isValid: string;
  updateUserId?: string | null;
  updateDt?: string | null;
  isValidLabel?: string;
}

export interface OutboundPhoneDetail extends OutboundPhoneRow {}

export interface OutboundPhoneSaveRequest {
  sapId?: string | null;
  phoneNo: string;
  isValid: string;
}

export interface OutboundPhoneOption {
  value: string;
  labelCn: string;
  labelEn: string;
}

export interface OutboundPhonePreAddResponse {
  validOptions: OutboundPhoneOption[];
}

export interface OutboundPhonePreUpdateResponse {
  validOptions: OutboundPhoneOption[];
  outboundPhone: OutboundPhoneDetail;
}

export interface OutboundPhoneCheckResponse {
  exists: boolean;
}

export interface OutboundPhoneQueryResponse {
  items: OutboundPhoneRow[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface OutboundPhoneQueryFilters {
  phoneNo?: string | null;
  isValid?: string | null;
  updateUserId?: string | null;
}

export interface OutboundPhonePageControl {
  size: number;
  page: number;
  filters?: OutboundPhoneQueryFilters;
}

export interface OutboundPhoneCategoryOption {
  taskCategoryId: string;
  taskCategoryNameCn: string;
  taskCategoryNameEn?: string | null;
}

export interface OutboundPhoneCategoryMappingRow {
  id: string;
  taskCategoryId: string;
  taskCategoryNameCn?: string | null;
  taskCategoryNameEn?: string | null;
  phoneNo: string;
}

export interface OutboundPhoneCategoryMappingAddRequest {
  phoneNo: string;
  taskCategoryId: string;
}

export interface OutboundPhoneCategoryMappingPreAddResponse {
  phoneOptions: OutboundPhoneOption[];
  taskCategoryOptions: OutboundPhoneCategoryOption[];
}

@Injectable({
  providedIn: 'root'
})
export class OutboundPhoneService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/wcs/bizparameters/outbound-phone';

  query(param: OutboundPhonePageControl): Observable<OutboundPhoneQueryResponse> {
    const { filters, ...pageParams } = param;
    return this.http.get(`${this.baseUrl}/query`, { ...pageParams, ...(filters || {}) });
  }

  preAdd(): Observable<OutboundPhonePreAddResponse> {
    return this.http.get(`${this.baseUrl}/preadd`);
  }

  preUpdate(sapId: string): Observable<OutboundPhonePreUpdateResponse> {
    return this.http.get(`${this.baseUrl}/preupdate`, { sapId });
  }

  getDetail(sapId: string): Observable<OutboundPhoneDetail> {
    return this.http.get(`${this.baseUrl}/viewdetail`, { sapId });
  }

  create(req: OutboundPhoneSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/add`, req, { needSuccessInfo: true });
  }

  update(req: OutboundPhoneSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, req, { needSuccessInfo: true });
  }

  delete(sapId: string): Observable<void> {
    return this.http.delete(`${this.baseUrl}/remove/${encodeURIComponent(sapId)}`, undefined, { needSuccessInfo: true });
  }

  checkPhoneNo(phoneNo: string, excludeSapId?: string | null): Observable<OutboundPhoneCheckResponse> {
    const params: Record<string, string> = { phoneNo };
    if (excludeSapId) {
      params['excludeSapId'] = excludeSapId;
    }
    return this.http.get(`${this.baseUrl}/check-phone-no`, params);
  }

  queryMappings(): Observable<OutboundPhoneCategoryMappingRow[]> {
    return this.http.get(`${this.baseUrl}/category-mapping/query`);
  }

  mappingPreAdd(): Observable<OutboundPhoneCategoryMappingPreAddResponse> {
    return this.http.get(`${this.baseUrl}/category-mapping/preadd`);
  }

  addMapping(req: OutboundPhoneCategoryMappingAddRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/category-mapping/add`, req, { needSuccessInfo: true });
  }

  deleteMapping(id: string): Observable<void> {
    return this.http.delete(`${this.baseUrl}/category-mapping/remove/${encodeURIComponent(id)}`, undefined, { needSuccessInfo: true });
  }
}
