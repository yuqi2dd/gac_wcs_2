import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '@core/services/types';

export interface NoticeListItem {
  noticeId: string;
  title: string;
  body: string;
  createUser: string;
  createDatetime?: string | Date | null;
  modifyUser?: string | null;
  modifyDatetime?: string | Date | null;
  invalidDate?: string | Date | null;
}

export interface NoticeDetail {
  noticeId: string;
  title: string;
  body: string;
  createUser: string;
  createDatetime?: string | Date | null;
  modifyUser?: string | null;
  modifyDatetime?: string | Date | null;
  invalidDate?: string | Date | null;
  roleIds: string[];
}

export interface NoticeQueryRequest {
  title?: string;
}

export interface NoticeSaveRequest {
  title: string;
  body: string;
  invalidDate: Date;
  roleIds: string[];
}

export interface NoticeRoleOption {
  label: string;
  value: string;
}

export interface NoticeOptionsResponse {
  roles: NoticeRoleOption[];
}

@Injectable({
  providedIn: 'root'
})
export class NoticeManagementService {
  http = inject(BaseHttpService);

  public query(param: SearchCommonVO<NoticeQueryRequest>): Observable<PageInfo<NoticeListItem>> {
    return this.http.post('/notice/query', param);
  }

  public detail(noticeId: string): Observable<NoticeDetail> {
    return this.http.get(`/notice/detail/${encodeURIComponent(String(noticeId))}`);
  }

  public options(): Observable<NoticeOptionsResponse> {
    return this.http.get('/notice/options');
  }

  public create(req: NoticeSaveRequest): Observable<void> {
    return this.http.post('/notice/create', req, { needSuccessInfo: true });
  }

  public update(noticeId: string, req: NoticeSaveRequest): Observable<void> {
    return this.http.put(`/notice/update/${encodeURIComponent(String(noticeId))}`, req, { needSuccessInfo: true });
  }

  public delete(noticeId: string): Observable<void> {
    return this.http.delete(`/notice/delete/${encodeURIComponent(String(noticeId))}`, undefined, { needSuccessInfo: true });
  }
}
