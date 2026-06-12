import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

import { BaseHttpService } from '@core/services/http/base-http.service';

interface ClientGroupCodeQueryResponse {
  pager: {
    items: RawClientGroupCodeDetail[];
    total: number;
  };
}

interface RawClientGroupCodeDetail {
  clientGroupId: string;
  groupName: string;
  description: string | null;
  updateUserId: string;
  updateDt: string;
}

export interface ClientGroupCodeDetail {
  clientGroupId: string;
  groupName: string;
  description: string | null;
  updateUserId: string;
  updateDt: string;
}

export interface ClientGroupCodeAddRequest {
  clientGroupId: string;
  clientGroupName: string;
  description: string | null;
}

export interface ClientGroupCodeUpdateRequest {
  clientGroupId: string;
  clientGroupName: string;
  description: string | null;
}

export interface ClientGroupCodeDeleteRequest {
  clientGroupId: string[];
}

@Injectable({
  providedIn: 'root'
})
export class ClientGroupCodeService {
  private http = inject(BaseHttpService);

  query(params: { page?: number; size?: number; sys_query_field?: string; sys_query_value?: string }): Observable<{ list: ClientGroupCodeDetail[]; total: number }> {
    return this.http.get<ClientGroupCodeQueryResponse>('/wcs/caseflag/clientGroupCode/query', params).pipe(
      map(response => ({
        list: response.pager.items.map(this.toClientGroupCodeDetail),
        total: response.pager.total
      }))
    );
  }

  getDetail(clientGroupId: string): Observable<ClientGroupCodeDetail> {
    return this.http.get<RawClientGroupCodeDetail>('/wcs/caseflag/clientGroupCode/detail', { clientGroupId }).pipe(map(this.toClientGroupCodeDetail));
  }

  preAdd(clientGroupId?: string): Observable<any> {
    return this.http.get('/wcs/caseflag/clientGroupCode/pre-add', { clientGroupId });
  }

  add(req: ClientGroupCodeAddRequest): Observable<void> {
    return this.http.post('/wcs/caseflag/clientGroupCode/add', req);
  }

  preUpdate(clientGroupId: string): Observable<ClientGroupCodeDetail> {
    return this.http.get<RawClientGroupCodeDetail>('/wcs/caseflag/clientGroupCode/pre-update', { clientGroupId }).pipe(map(this.toClientGroupCodeDetail));
  }

  update(req: ClientGroupCodeUpdateRequest): Observable<void> {
    return this.http.post('/wcs/caseflag/clientGroupCode/update', req);
  }

  remove(req: ClientGroupCodeDeleteRequest): Observable<void> {
    return this.http.post('/wcs/caseflag/clientGroupCode/remove', req);
  }

  private toClientGroupCodeDetail(item: RawClientGroupCodeDetail): ClientGroupCodeDetail {
    return {
      clientGroupId: item.clientGroupId,
      groupName: item.groupName,
      description: item.description,
      updateUserId: item.updateUserId,
      updateDt: item.updateDt
    };
  }
}
