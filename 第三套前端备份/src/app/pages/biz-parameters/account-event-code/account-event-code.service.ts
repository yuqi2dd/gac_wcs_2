import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface AccountEventCode {
  eventKey: string;
  mainEventType: string;
  mainEventDec?: string | null;
  subEventType: string;
  subEventDec?: string | null;
  amountCode: string;
  amountDec?: string | null;
  updateUserId?: string | null;
  updateDt?: string | null;
}

export interface AccountEventCodeQueryResponse {
  items: AccountEventCode[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface AccountEventCodePreUpdateResponse {
  accountEventCode: AccountEventCode;
}

export interface AccountEventCodeSearchParam {
  eventKey?: string | null;
  mainEventType?: string | null;
  mainEventDec?: string | null;
  subEventType?: string | null;
  subEventDec?: string | null;
  amountCode?: string | null;
  amountDec?: string | null;
  updateUserId?: string | null;
  updateDt?: string | null;
}

export interface PageControl {
  size: number;
  page: number;
  filters?: AccountEventCodeSearchParam;
}

@Injectable({
  providedIn: 'root'
})
export class AccountEventCodeService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/wcs/account/event/code';

  query(param: PageControl): Observable<AccountEventCodeQueryResponse> {
    const { filters, ...pageParams } = param;
    return this.http.get(`${this.baseUrl}/query`, { ...pageParams, ...(filters || {}) });
  }

  getDetail(eventKey: string): Observable<AccountEventCode> {
    return this.http.get(`${this.baseUrl}/viewdetail`, { eventKey });
  }

  preAdd(): Observable<void> {
    return this.http.get(`${this.baseUrl}/preadd`);
  }

  preUpdate(eventKey: string): Observable<AccountEventCodePreUpdateResponse> {
    return this.http.get(`${this.baseUrl}/preupdate`, { eventKey });
  }

  create(req: AccountEventCode): Observable<void> {
    return this.http.post(`${this.baseUrl}/add`, req, { needSuccessInfo: true });
  }

  update(req: AccountEventCode): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, req, { needSuccessInfo: true });
  }

  delete(eventKey: string): Observable<void> {
    return this.http.delete(`${this.baseUrl}/remove/${encodeURIComponent(eventKey)}`, undefined, { needSuccessInfo: true });
  }
}
