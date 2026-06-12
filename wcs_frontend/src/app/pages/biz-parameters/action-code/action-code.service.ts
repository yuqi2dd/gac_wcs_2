import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { PageInfo, SearchCommonVO  } from '@app/core/services/types';
import { BaseHttpService } from '@app/core/services/http/base-http.service';

interface ActionCodeQueryResponse {
  pager: {
    items: ActionCode[];
      // items: T[];
    total: number;
    page: number;
    size: number;
    pages: number;
    first: boolean;
    last: boolean;
  };
}

export interface ActionCode {
    collectionCodeId: string;
    collectionCodeName: string;
    collectionCodeComment: string;
    score: number;
    isContactable: string;
    isEffectable: string;
    isPtpAmount: string;
    isStatble: string;
    oneContactPerDay: string;
    timeUnit: string;
    appointmentDay: number;
    modifyUser: string;
    modifyDatetime: string;
}

export type ActionCodePreUpdate = {
    pkValue: string;
    record: ActionCode;
}

export type PageControl = {
  size: number;
  page: number;
}

@Injectable({
  providedIn: 'root'
})
export class ActionCodeService {

  http = inject(BaseHttpService);
  baseUrl = "/wcs/collectioncode/collectioncode";
  public getActionCode(param: PageControl): Observable<ActionCodeQueryResponse> {
    return this.http.get(`${this.baseUrl}/query`, param);
  }
  public getDetail(collectionCodeId: string): Observable<ActionCode> {
        return this.http.get(`${this.baseUrl}/detail`,{collectionCodeId: collectionCodeId});
  }

  public preAdd(): Observable<ActionCode>{
        return this.http.get(`${this.baseUrl}/pre-add`, { needSuccessInfo: true });
  }

  public preUpdate(collectionCodeId: string): Observable<ActionCodePreUpdate>{
        return this.http.get(`${this.baseUrl}/pre-update`, {collectionCodeId: collectionCodeId});
  }

  public create(req: ActionCode): Observable<void> {
        return this.http.post(`${this.baseUrl}/add`, req, { needSuccessInfo: true });
  }

  public update(req: ActionCode): Observable<void> {
        return this.http.post(`${this.baseUrl}/update`, req, { needSuccessInfo: true });
  }

  public delete(collectionCodeId: string): Observable<void> {
        return this.http.post(`${this.baseUrl}/remove`,  {collectionCodeId:[collectionCodeId]}
          , { needSuccessInfo: true });
  }
}
