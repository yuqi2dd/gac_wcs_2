import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface CollectionCodeDetail {
  collectionCodeId: string;
  collectionCodeName: string;
  collectionCodeNameI18N?: string | null;
  collectionCodeComment: string;
  collectionCodeCommentI18N?: string | null;
  isEffectable: 'Y' | 'N';
  isPtpAmount: 'Y' | 'N';
  appointmentDay: number;
  blPhoneColl: 'Y' | 'N';
  blFieldColl: 'Y' | 'N';
  blOutsrColl: 'Y' | 'N';
  blLitigColl: 'Y' | 'N';
  blPreWrtoff: 'Y' | 'N';
  blOtherBowl: 'Y' | 'N';
  blRepossCol: 'Y' | 'N';
  blInfRepair: 'Y' | 'N';
  modifyUser?: string | null;
  modifyDatetime?: string | null;
}

export interface CollectionCodeQueryResponse {
  items: CollectionCodeDetail[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
}

export interface CollectionCodePreUpdateResponse {
  record: CollectionCodeDetail;
}

export interface CollectionCodeSaveRequest {
  collectionCodeId: string;
  collectionCodeName: string;
  collectionCodeComment: string;
  isEffectable: 'Y' | 'N';
  isPtpAmount: 'Y' | 'N';
  appointmentDay: number;
  blPhoneColl: 'Y' | 'N';
  blFieldColl: 'Y' | 'N';
  blOutsrColl: 'Y' | 'N';
  blLitigColl: 'Y' | 'N';
  blPreWrtoff: 'Y' | 'N';
  blOtherBowl: 'Y' | 'N';
  blRepossCol: 'Y' | 'N';
  blInfRepair: 'Y' | 'N';
}

export interface CollectionCodeRemoveRequest {
  collectionCodeId: string[];
}

@Injectable({
  providedIn: 'root'
})
export class CollectionCodeService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/wcs/collectioncode';

  query(page: number, size: number): Observable<CollectionCodeQueryResponse> {
    return this.http.get(`${this.baseUrl}/query`, { page, size });
  }

  preAdd(): Observable<void> {
    return this.http.get(`${this.baseUrl}/preadd`);
  }

  detail(collectionCodeId: string): Observable<CollectionCodeDetail> {
    return this.http.get(`${this.baseUrl}/detail`, { collectionCodeId });
  }

  preUpdate(collectionCodeId: string): Observable<CollectionCodePreUpdateResponse> {
    return this.http.get(`${this.baseUrl}/preupdate`, { collectionCodeId });
  }

  add(request: CollectionCodeSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/add`, request, { needSuccessInfo: true });
  }

  update(request: CollectionCodeSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, request, { needSuccessInfo: true });
  }

  remove(request: CollectionCodeRemoveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/remove`, request, { needSuccessInfo: true });
  }
}
