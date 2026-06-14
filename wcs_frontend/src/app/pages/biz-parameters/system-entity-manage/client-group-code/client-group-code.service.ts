import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface ClientGroupCodeDetail {
  clientGroupId: string;
  clientGroupName: string;
  description?: string | null;
  updateUserId?: string | null;
  updateDt?: string | null;
}

export interface ClientGroupCodeQueryResponse {
  items: ClientGroupCodeDetail[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface ClientGroupCodePreUpdateResponse {
  record: ClientGroupCodeDetail;
}

export interface ClientGroupCodeSaveRequest {
  clientGroupId: string;
  clientGroupName: string;
  description?: string | null;
}

export interface ClientGroupCodeRemoveRequest {
  clientGroupId: string[];
}

@Injectable({
  providedIn: 'root'
})
export class ClientGroupCodeService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/wcs/systementity/clientgroupcode';

  query(page: number, size: number): Observable<ClientGroupCodeQueryResponse> {
    return this.http.get(`${this.baseUrl}/query`, { page, size });
  }

  preAdd(): Observable<void> {
    return this.http.get(`${this.baseUrl}/preadd`);
  }

  detail(clientGroupId: string): Observable<ClientGroupCodeDetail> {
    return this.http.get(`${this.baseUrl}/detail`, { clientGroupId });
  }

  preUpdate(clientGroupId: string): Observable<ClientGroupCodePreUpdateResponse> {
    return this.http.get(`${this.baseUrl}/preupdate`, { clientGroupId });
  }

  add(request: ClientGroupCodeSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/add`, request, { needSuccessInfo: true });
  }

  update(request: ClientGroupCodeSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, request, { needSuccessInfo: true });
  }

  remove(request: ClientGroupCodeRemoveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/remove`, request, { needSuccessInfo: true });
  }
}
