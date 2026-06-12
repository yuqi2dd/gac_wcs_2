import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

import { BaseHttpService } from '@core/services/http/base-http.service';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

interface AttachmentTypeQueryResponse {
  items: RawAttachmentTypeDetail[];
  total: number;
}

interface RawAttachmentTypeDetail {
  typId: string;
  typName: string;
  typDesc: string | null;
  isvalid: 'Y' | 'N';
}

export interface AttachmentTypeDetail {
  attachmentTypeId: string;
  attachmentTypeName: string;
  description: string | null;
  status: 'Y' | 'N';
}

export interface AttachmentTypeAddRequest {
  typId: string;
  typName: string;
  isvalid: 'Y' | 'N';
  typDesc: string | null;
}

export interface AttachmentTypeDeleteRequest {
  typId: string[];
}

@Injectable({
  providedIn: 'root'
})
export class SystemEntityManageService {
  private http = inject(BaseHttpService);

  query(param: { pageIndex: number; pageSize: number }): Observable<{ list: AttachmentTypeDetail[]; total: number }> {
    return this.http.get<AttachmentTypeQueryResponse>('/supplement/attachmentType/query', param).pipe(
      map(response => {
        return {
          list: response.items.map(item => ({
            attachmentTypeId: item.typId,
            attachmentTypeName: item.typName,
            description: item.typDesc,
            status: item.isvalid
          })),
          total: response.total
        };
      })
    );
  }

  getDetail(attachmentTypeId: string): Observable<AttachmentTypeDetail> {
    return this.http.get<NzSafeAny>(`/supplement/attachmentType/detail`, { typId: attachmentTypeId }).pipe(
      map(item => {
        return {
          attachmentTypeId: item.typId,
          attachmentTypeName: item.typName,
          description: item.typDesc,
          status: item.isvalid
        };
      })
    );
  }

  add(req: AttachmentTypeAddRequest): Observable<void> {
    return this.http.post('/supplement/attachmentType/add', req);
  }

  update(attachmentTypeId: string, req: AttachmentTypeAddRequest): Observable<void> {
    return this.http.post(`/supplement/attachmentType/update`, { attachmentTypeId, ...req });
  }

  delete(req: AttachmentTypeDeleteRequest): Observable<void> {
    return this.http.post(`/supplement/attachmentType/remove`, req);
  }

  queryCodeTable(): Observable<Array<{ code: string; value: string }>> {
    return this.http.get('/supplement/attachmentType/query-code-table');
  }
}
