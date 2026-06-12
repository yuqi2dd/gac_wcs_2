import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

import { BaseHttpService } from '@core/services/http/base-http.service';

interface OverdueFlagQueryResponse {
  pager: {
    items: RawOverdueFlagDetail[];
    total: number;
  };
}

interface RawOverdueFlagDetail {
  overdueGroupId: string;
  overdueName: string;
  description: string | null;
  updateUserId: string;
  updateTime: string;
}

export interface OverdueFlagDetail {
  overdueGroupId: string;
  overdueName: string;
  description: string | null;
  updateUserId: string;
  updateTime: string;
}

export interface OverdueFlagAddRequest {
  overdueGroupId: string;
  overdueGroupName: string;
  description: string | null;
}

export interface OverdueFlagUpdateRequest {
  overdueGroupId: string;
  overdueGroupName: string;
  description: string | null;
}

export interface OverdueFlagDeleteRequest {
  overdueGroupId: string[];
}

@Injectable({
  providedIn: 'root'
})
export class OverdueFlagService {
  private http = inject(BaseHttpService);

  query(params: { page?: number; size?: number; sys_query_field?: string; sys_query_value?: string }): Observable<{ list: OverdueFlagDetail[]; total: number }> {
    return this.http.get<OverdueFlagQueryResponse>('/wcs/caseflag/overdueflag/query', params).pipe(
      map(response => ({
        list: response.pager.items.map(this.toOverdueFlagDetail),
        total: response.pager.total
      }))
    );
  }

  getDetail(overdueGroupId: string): Observable<OverdueFlagDetail> {
    return this.http.get<RawOverdueFlagDetail>('/wcs/caseflag/overdueflag/detail', { overdueGroupId }).pipe(map(this.toOverdueFlagDetail));
  }

  preAdd(overdueGroupId?: string): Observable<any> {
    return this.http.get('/wcs/caseflag/overdueflag/pre-add', { overdueGroupId });
  }

  add(req: OverdueFlagAddRequest): Observable<void> {
    return this.http.post('/wcs/caseflag/overdueflag/add', req);
  }

  preUpdate(overdueGroupId: string): Observable<OverdueFlagDetail> {
    return this.http.get<RawOverdueFlagDetail>('/wcs/caseflag/overdueflag/pre-update', { overdueGroupId }).pipe(map(this.toOverdueFlagDetail));
  }

  update(req: OverdueFlagUpdateRequest): Observable<void> {
    return this.http.post('/wcs/caseflag/overdueflag/update', req);
  }

  remove(req: OverdueFlagDeleteRequest): Observable<void> {
    return this.http.post('/wcs/caseflag/overdueflag/remove', req);
  }

  private toOverdueFlagDetail(item: RawOverdueFlagDetail): OverdueFlagDetail {
    return {
      overdueGroupId: item.overdueGroupId,
      overdueName: item.overdueName,
      description: item.description,
      updateUserId: item.updateUserId,
      updateTime: item.updateTime
    };
  }
}
