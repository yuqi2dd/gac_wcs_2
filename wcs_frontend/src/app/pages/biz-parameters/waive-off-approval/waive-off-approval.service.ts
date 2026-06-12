import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { PageInfo, SearchCommonVO  } from '@app/core/services/types';
import { BaseHttpService } from '@app/core/services/http/base-http.service';

interface WaiveOffQueryResponse {
  pager: {
    items: WaiveOff[];
      // items: T[];
    total: number;
    page: number;
    size: number;
    pages: number;
    first: boolean;
    last: boolean;
  };
}
export interface WaiveOff {
    seq: string;
    caseTypeId: string;//催收阶段
    userType: string;//用户类型
    positionId: string;//岗位
    maxWaiveAmt: number;//减免上限
    isvalid: string;//是否有效
}

type WaiveOffPreAdd = {
  caseStage: [{
    id: string;
    value: string;
  }];
  feeWaiveUserType: [{
    id: string;
    value: string;
  }];
  positionType: [{
    id: string;
    value: string;
  }]
}

type WaiveOffPreUpdate = {
  record: WaiveOff;
  caseStage: {
    id: string;
    value: string;
  }[];
  feeWaiveUserType: {
    id: string;
    value: string;
  }[];
  positionType: {
    id: string;
    value: string;
  }[]
}

export type WaiveOffDetail = {
    waiveOff: WaiveOff
}

export type PageControl = {
  size: number;
  page: number;
}

@Injectable({
  providedIn: 'root'
})
export class WaiveOffService {

  http = inject(BaseHttpService);
  fetchUrl = "/wcs/waiveoff/ctwaiveoff";
  public getWaiveOff(param: PageControl): Observable<WaiveOffQueryResponse> {
    return this.http.get(`${this.fetchUrl}/list`, param);
  }
  public getDetail(seq: string): Observable<WaiveOffDetail> {
        return this.http.get(`${this.fetchUrl}/view-detail`,{seq});
  }

  public preAdd(): Observable<WaiveOffPreAdd>{
        return this.http.get(`${this.fetchUrl}/preAdd`, { needSuccessInfo: true });
  }

  public preUpdate(seq: string): Observable<WaiveOffPreUpdate>{
        return this.http.get(`${this.fetchUrl}/preUpdate`, {seq});
  }

  public create(req: WaiveOff): Observable<void> {
        return this.http.post(`${this.fetchUrl}/add`, req, { needSuccessInfo: true });
  }

  public update(req: WaiveOff): Observable<void> {
        return this.http.post(`${this.fetchUrl}/update`, req, { needSuccessInfo: true });
  }

  public delete(seq: string): Observable<void> {
        return this.http.delete(`${this.fetchUrl}/delete`, {seq}, { needSuccessInfo: true });
  }


}
