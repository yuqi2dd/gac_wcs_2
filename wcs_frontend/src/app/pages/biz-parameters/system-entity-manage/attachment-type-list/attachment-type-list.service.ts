import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface AttachmentTypeDetail {
  typId: string;
  typName: string;
  typDesc?: string | null;
  isvalid: 'Y' | 'N';
}

export interface AttachmentTypeQueryResponse {
  items: AttachmentTypeDetail[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface AttachmentTypePreUpdateResponse {
  record: AttachmentTypeDetail;
}

export interface AttachmentTypeSaveRequest {
  typId: string;
  typName: string;
  typDesc?: string | null;
  isvalid: 'Y' | 'N';
}

export interface AttachmentTypeRemoveRequest {
  typId: string[];
}

@Injectable({
  providedIn: 'root'
})
export class AttachmentTypeService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/wcs/systementity/attachmenttype';

  query(page: number, size: number): Observable<AttachmentTypeQueryResponse> {
    return this.http.get(`${this.baseUrl}/query`, { page, size });
  }

  preAdd(): Observable<void> {
    return this.http.get(`${this.baseUrl}/preadd`);
  }

  detail(typId: string): Observable<AttachmentTypeDetail> {
    return this.http.get(`${this.baseUrl}/detail`, { typId });
  }

  preUpdate(typId: string): Observable<AttachmentTypePreUpdateResponse> {
    return this.http.get(`${this.baseUrl}/preupdate`, { typId });
  }

  add(request: AttachmentTypeSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/add`, request, { needSuccessInfo: true });
  }

  update(request: AttachmentTypeSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, request, { needSuccessInfo: true });
  }

  remove(request: AttachmentTypeRemoveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/remove`, request, { needSuccessInfo: true });
  }
}
