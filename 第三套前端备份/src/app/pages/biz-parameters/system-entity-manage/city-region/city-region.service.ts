import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface CityRegionDetail {
  regionCode: string;
  regionName: string;
  regionDescription?: string | null;
  regionNameEn?: string | null;
  regionDescriptionEn?: string | null;
  isvalid: 'Y' | 'N';
}

export interface CityRegionQueryResponse {
  items: CityRegionDetail[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface CityRegionPreUpdateResponse {
  record: CityRegionDetail;
}

export interface CityRegionSaveRequest {
  regionCode: string;
  regionName: string;
  regionDescription?: string | null;
  regionNameEn?: string | null;
  regionDescriptionEn?: string | null;
  isvalid: 'Y' | 'N';
}

export interface CityRegionRemoveRequest {
  regionCode: string[];
}

@Injectable({
  providedIn: 'root'
})
export class CityRegionService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/wcs/systementity/cityregion';

  query(page: number, size: number): Observable<CityRegionQueryResponse> {
    return this.http.get(`${this.baseUrl}/query`, { page, size });
  }

  preAdd(): Observable<void> {
    return this.http.get(`${this.baseUrl}/preadd`);
  }

  detail(regionCode: string): Observable<CityRegionDetail> {
    return this.http.get(`${this.baseUrl}/detail`, { regionCode });
  }

  preUpdate(regionCode: string): Observable<CityRegionPreUpdateResponse> {
    return this.http.get(`${this.baseUrl}/preupdate`, { regionCode });
  }

  add(request: CityRegionSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/add`, request, { needSuccessInfo: true });
  }

  update(request: CityRegionSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, request, { needSuccessInfo: true });
  }

  remove(request: CityRegionRemoveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/remove`, request, { needSuccessInfo: true });
  }
}
