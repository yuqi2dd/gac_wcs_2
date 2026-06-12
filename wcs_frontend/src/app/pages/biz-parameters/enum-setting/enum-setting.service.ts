import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { PageInfo, SearchCommonVO  } from '@app/core/services/types';
import { BaseHttpService } from '@app/core/services/http/base-http.service';

interface EnumSettingQueryResponse {
  pager: {
    items: EnumSetting[];
      // items: T[];
    total: number;
    page: number;
    size: number;
    pages: number;
    first: boolean;
    last: boolean;
  }
}

export interface EnumSetting {
    enumId: number;//枚举值ID
    enumName: string; //枚举值类型
    id: string;//ID
    value: string;//值
    desc: string;//描述
    descEn: string;//英文描述
    updateUserId: string;//更新人
    updateDate: string;//更新时间
    isValid: string;//是否有效
    order: number;//排序
}

export type EnumSettingPreUpdate = {
    pkValue: string;
    record: EnumSetting;
}

export type PageControl = {
  size: number;
  page: number;
}


@Injectable({
  providedIn: 'root'
})
export class EnumSettingService {

  http = inject(BaseHttpService);
  baseUrl = "/wcs/enummanage/enum";
  public query(param: PageControl): Observable<EnumSettingQueryResponse> {
    return this.http.get(`${this.baseUrl}/query`, param);
  }
  public getDetail(enumId: string): Observable<EnumSetting> {
        return this.http.get(`${this.baseUrl}/viewdetail`,{enumId});
  }

  public preAdd(): Observable<void>{
        return this.http.get(`${this.baseUrl}/preadd`, { needSuccessInfo: true });
  }

  public preUpdate(enumId: string): Observable<EnumSettingPreUpdate>{
        return this.http.get(`${this.baseUrl}/preupdate`, {enumId});
  }

  public create(req: EnumSetting): Observable<void> {
        return this.http.post(`${this.baseUrl}/add`, req, { needSuccessInfo: true });
  }

  public update(req: EnumSetting): Observable<void> {
        return this.http.post(`${this.baseUrl}/update`, req, { needSuccessInfo: true });
  }

  public delete(enumId: string): Observable<void> {
        return this.http.delete(`${this.baseUrl}/remove/${encodeURIComponent(enumId)}`);
  }
}
