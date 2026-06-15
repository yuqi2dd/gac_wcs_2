import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface CsUserAreaOption {
  value: string;
  labelCn?: string | null;
  labelEn?: string | null;
  labelI18N?: string | null;
}

export interface CsUserAreaDetail {
  userId: string;
  userNameCn?: string | null;
  userNameEn?: string | null;
  userNameI18N?: string | null;
  areaCode: string;
  areaNameCn?: string | null;
  areaNameEn?: string | null;
  areaNameI18N?: string | null;
  taskCategory: string;
  taskCategoryLabel?: string | null;
  type: 'Y' | 'N';
  typeLabel?: string | null;
  positionId: string;
  positionNameCn?: string | null;
  positionNameEn?: string | null;
  positionNameI18N?: string | null;
  outsourceLitigaFlag: 'Y' | 'N' | 'A';
  outsourceLitigaFlagLabel?: string | null;
  odDaysStart: number;
  odDaysEnd: number;
}

export interface CsUserAreaQueryResponse {
  items: CsUserAreaDetail[];
  total: number;
  page: number;
  size: number;
  pages: number;
  first: boolean;
  last: boolean;
  userOptions: CsUserAreaOption[];
}

export interface CsUserAreaPreAddResponse {
  positions: CsUserAreaOption[];
  areas: CsUserAreaOption[];
  taskCategories: CsUserAreaOption[];
  types: CsUserAreaOption[];
  outsourceLitigaFlags: CsUserAreaOption[];
}

export interface CsUserAreaPreUpdateResponse {
  record: CsUserAreaDetail;
}

export interface CsUserAreaUsersByPositionResponse {
  users: CsUserAreaOption[];
}

export interface CsUserAreaSaveRequest {
  userId: string;
  areaCode: string;
  taskCategory: string;
  positionId: string;
  type: 'Y' | 'N';
  outsourceLitigaFlag: 'Y' | 'N' | 'A';
  odDaysStart: number;
  odDaysEnd: number;
}

export interface CsUserAreaUpdateRequest extends CsUserAreaSaveRequest {}

export interface CsUserAreaRemoveRequest extends CsUserAreaSaveRequest {}

export interface CsUserAreaPreUpdateParams {
  userId: string;
  areaCode: string;
  taskCategory: string;
  positionId: string;
  type: 'Y' | 'N';
  outsourceLitigaFlag: 'Y' | 'N' | 'A';
}

@Injectable({
  providedIn: 'root'
})
export class CsUserAreaService {
  private readonly http = inject(BaseHttpService);
  private readonly baseUrl = '/wcs/csuserarea';

  query(page: number, size: number, userId?: string): Observable<CsUserAreaQueryResponse> {
    return this.http.get(`${this.baseUrl}/query`, { page, size, userId: userId || undefined });
  }

  preAdd(): Observable<CsUserAreaPreAddResponse> {
    return this.http.get(`${this.baseUrl}/preadd`);
  }

  usersByPosition(positionId: string): Observable<CsUserAreaUsersByPositionResponse> {
    return this.http.get(`${this.baseUrl}/users-by-position`, { positionId });
  }

  preUpdate(params: CsUserAreaPreUpdateParams): Observable<CsUserAreaPreUpdateResponse> {
    return this.http.get(`${this.baseUrl}/preupdate`, params);
  }

  add(request: CsUserAreaSaveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/add`, request, { needSuccessInfo: true });
  }

  update(request: CsUserAreaUpdateRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/update`, request, { needSuccessInfo: true });
  }

  remove(request: CsUserAreaRemoveRequest): Observable<void> {
    return this.http.post(`${this.baseUrl}/remove`, request, { needSuccessInfo: true });
  }
}
