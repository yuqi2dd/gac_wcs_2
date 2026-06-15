import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';
import { PageInfo } from '@app/core/services/types';

export type FieldCityMappingType = 'FIELD' | 'CONTROLLER';

export interface FieldCityStateOption {
  stateCode: string;
  stateName: string;
}

export interface FieldCityCityOption {
  stateCode: string;
  cityCode: string;
  cityName: string;
}

export interface FieldCityItem {
  cityCode: string | null;
  cityName: string | null;
  positionId: string;
  positionName: string | null;
  power: number;
}

export interface FieldCityInitResponse {
  mappingType: FieldCityMappingType;
  title: string;
  titleEn: string;
  stateList: FieldCityStateOption[];
  cityList: FieldCityCityOption[];
}

export interface FieldCityQueryResponse {
  mappingType: FieldCityMappingType;
  allCityMode: boolean;
  selectedCity: FieldCityCityOption | null;
  page: PageInfo<FieldCityItem> | null;
  list: FieldCityItem[];
}

export interface FieldCityPositionOption {
  positionId: string;
  positionName: string | null;
}

export interface FieldCityPreAddResponse {
  mappingType: FieldCityMappingType;
  city: FieldCityCityOption;
  candidates: FieldCityPositionOption[];
}

export interface FieldCityDetail {
  mappingType: FieldCityMappingType;
  cityCode: string;
  cityName: string | null;
  positionId: string;
  positionName: string | null;
  power: number;
}

export interface FieldCityCreateRequest {
  mappingType: FieldCityMappingType;
  cityCode: string;
  positionId: string;
  power: number;
}

export interface FieldCityUpdateRequest {
  mappingType: FieldCityMappingType;
  power: number;
}

@Injectable({
  providedIn: 'root'
})
export class FieldCityService {
  private readonly http = inject(BaseHttpService);

  init(mappingType: FieldCityMappingType): Observable<FieldCityInitResponse> {
    return this.http.get('/field-city/init', { mappingType });
  }

  query(mappingType: FieldCityMappingType, cityCode: string | null, pageIndex: number, pageSize: number): Observable<FieldCityQueryResponse> {
    return this.http.get('/field-city/mappings', {
      mappingType,
      cityCode: cityCode || undefined,
      pageIndex,
      pageSize
    });
  }

  preAdd(mappingType: FieldCityMappingType, cityCode: string): Observable<FieldCityPreAddResponse> {
    return this.http.get('/field-city/pre-add', { mappingType, cityCode });
  }

  create(req: FieldCityCreateRequest): Observable<void> {
    return this.http.post('/field-city/create', req, { needSuccessInfo: true });
  }

  detail(mappingType: FieldCityMappingType, cityCode: string, positionId: string): Observable<FieldCityDetail> {
    return this.http.get(`/field-city/detail/${encodeURIComponent(cityCode)}/${encodeURIComponent(positionId)}`, { mappingType });
  }

  update(cityCode: string, positionId: string, req: FieldCityUpdateRequest): Observable<void> {
    return this.http.put(`/field-city/update/${encodeURIComponent(cityCode)}/${encodeURIComponent(positionId)}`, req, { needSuccessInfo: true });
  }

  delete(mappingType: FieldCityMappingType, cityCode: string, positionId: string): Observable<void> {
    return this.http.delete(`/field-city/delete/${encodeURIComponent(cityCode)}/${encodeURIComponent(positionId)}`, { mappingType }, { needSuccessInfo: true });
  }
}
