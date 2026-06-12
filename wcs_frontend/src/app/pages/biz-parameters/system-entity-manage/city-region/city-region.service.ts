import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

import { BaseHttpService } from '@core/services/http/base-http.service';

interface CityRegionQueryResponse {
  pager: {
    items: RawCityRegionDetail[];
    total: number;
  };
}

interface RawCityRegionDetail {
  regionCode: string;
  regionName: string;
  regionDescription: string | null;
  isActive: 'Y' | 'N';
}

export interface CityRegionDetail {
  regionCode: string;
  regionName: string;
  regionDescription: string | null;
  isActive: 'Y' | 'N';
}

export interface CityRegionAddRequest {
  regionCode: string;
  regionName: string;
  regionDesc: string | null;
  regionNameEn: string;
  regionDescEn: string | null;
  isvalid: 'Y' | 'N';
}

export interface CityRegionUpdateRequest {
  regionCode: string;
  regionName: string;
  regionDescription: string | null;
  isActive: 'Y' | 'N';
}

export interface CityRegionDeleteRequest {
  regionCode: string[];
}

@Injectable({
  providedIn: 'root'
})
export class CityRegionService {
  private http = inject(BaseHttpService);

  query(params: { sys_query_field?: string; sys_query_value?: string }): Observable<{ list: CityRegionDetail[]; total: number }> {
    // No pagination for this module
    return this.http.get<CityRegionQueryResponse>('/workbench/cityRegion/query', params).pipe(
      map(response => ({
        list: response.pager.items.map(this.toCityRegionDetail),
        total: response.pager.total
      }))
    );
  }

  getDetail(regionCode: string): Observable<CityRegionDetail> {
    return this.http.get<RawCityRegionDetail>('/workbench/cityRegion/detail', { regionCode }).pipe(map(this.toCityRegionDetail));
  }

  // preAdd(regionCode?: string): Observable<any> {
  //   return this.http.get('/workbench/cityRegion/pre-add', { regionCode });
  // }

  add(req: CityRegionAddRequest): Observable<void> {
    return this.http.post('/workbench/cityRegion/add', req);
  }

  preUpdate(regionCode: string): Observable<CityRegionDetail> {
    return this.http.get<RawCityRegionDetail>('/workbench/cityRegion/pre-update', { regionCode }).pipe(map(this.toCityRegionDetail));
  }

  update(req: CityRegionUpdateRequest): Observable<void> {
    return this.http.post('/workbench/cityRegion/update', req);
  }

  remove(req: CityRegionDeleteRequest): Observable<void> {
    return this.http.post('/workbench/cityRegion/remove', req);
  }

  private toCityRegionDetail(item: RawCityRegionDetail): CityRegionDetail {
    return {
      regionCode: item.regionCode,
      regionName: item.regionName,
      regionDescription: item.regionDescription,
      isActive: item.isActive
    };
  }
}
