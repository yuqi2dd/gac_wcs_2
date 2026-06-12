import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

import { BaseHttpService } from '@core/services/http/base-http.service';

interface FraudFlagQueryResponse {
  pager: {
    items: RawFraudFlagDetail[];
    total: number;
  };
}

interface RawFraudFlagDetail {
  fraudId: string;
  fraudName: string;
  description: string | null;
  updateUserId: string;
  updateDt: string;
}

export interface FraudFlagDetail {
  fraudId: string;
  fraudName: string;
  description: string | null;
  updateUserId: string;
  updateDt: string;
}

export interface FraudFlagAddRequest {
  fraudId: string;
  fraudName: string;
  description: string | null;
}

export interface FraudFlagUpdateRequest {
  fraudId: string;
  fraudName: string;
  description: string | null;
}

export interface FraudFlagDeleteRequest {
  fraudId: string[];
}

@Injectable({
  providedIn: 'root'
})
export class FraudFlagService {
  private http = inject(BaseHttpService);

  query(params: { page?: number; size?: number; sys_query_field?: string; sys_query_value?: string }): Observable<{ list: FraudFlagDetail[]; total: number }> {
    return this.http.get<FraudFlagQueryResponse>('/wcs/caseflag/fraudFlag/query', params).pipe(
      map(response => ({
        list: response.pager.items.map(this.toFraudFlagDetail),
        total: response.pager.total
      }))
    );
  }

  getDetail(fraudId: string): Observable<FraudFlagDetail> {
    return this.http.get<RawFraudFlagDetail>('/wcs/caseflag/fraudFlag/detail', { fraudId }).pipe(map(this.toFraudFlagDetail));
  }

  preAdd(fraudId?: string): Observable<any> {
    return this.http.get('/wcs/caseflag/fraudFlag/pre-add', { fraudId });
  }

  add(req: FraudFlagAddRequest): Observable<void> {
    return this.http.post('/wcs/caseflag/fraudFlag/add', req);
  }

  preUpdate(fraudId: string): Observable<FraudFlagDetail> {
    return this.http.get<RawFraudFlagDetail>('/wcs/caseflag/fraudFlag/pre-update', { fraudId }).pipe(map(this.toFraudFlagDetail));
  }

  update(req: FraudFlagUpdateRequest): Observable<void> {
    return this.http.post('/wcs/caseflag/fraudFlag/update', req);
  }

  remove(req: FraudFlagDeleteRequest): Observable<void> {
    return this.http.post('/wcs/caseflag/fraudFlag/remove', req);
  }

  private toFraudFlagDetail(item: RawFraudFlagDetail): FraudFlagDetail {
    return {
      fraudId: item.fraudId,
      fraudName: item.fraudName,
      description: item.description,
      updateUserId: item.updateUserId,
      updateDt: item.updateDt
    };
  }
}
