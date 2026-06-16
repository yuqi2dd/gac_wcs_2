import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface FraudFlagDetail {
  fraudId: string;
  fraudName: string;
  description?: string | null;
  updateUserId?: string | null;
  updateDt?: string | null;
}

export interface FraudFlagQueryResponse {
  items: FraudFlagDetail[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface FraudFlagPreUpdateResponse {
  record: FraudFlagDetail;
}

export interface FraudFlagSaveRequest {
  fraudId: string;
  fraudName: string;
  description?: string | null;
}

export interface FraudFlagRemoveRequest {
  fraudId: string[];
}

@Injectable({
  providedIn: 'root'
})
export class FraudFlagService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/wcs/systementity/fraudflag';

  query(page: number, size: number): Observable<FraudFlagQueryResponse> {
    return this.http.get(`${this.baseUrl}/query`, { page, size });
  }

  preAdd(): Observable<void> {
    return this.http.get(`${this.baseUrl}/preadd`);
  }

  detail(fraudId: string): Observable<FraudFlagDetail> {
    return this.http.get(`${this.baseUrl}/detail`, { fraudId });
  }

  preUpdate(fraudId: string): Observable<FraudFlagPreUpdateResponse> {
    return this.http.get(`${this.baseUrl}/preupdate`, { fraudId });
  }

  add(request: FraudFlagSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/add`, request, { needSuccessInfo: true });
  }

  update(request: FraudFlagSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, request, { needSuccessInfo: true });
  }

  remove(request: FraudFlagRemoveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/remove`, request, { needSuccessInfo: true });
  }
}
