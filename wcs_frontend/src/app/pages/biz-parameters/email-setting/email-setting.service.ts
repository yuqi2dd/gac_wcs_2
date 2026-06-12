import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { PageInfo, SearchCommonVO  } from '@app/core/services/types';
import { BaseHttpService } from '@app/core/services/http/base-http.service';

interface EmailSettingQueryResponse {
  pager: {
    items: EmailSetting[];
      // items: T[];
    total: number;
    page: number;
    size: number;
    pages: number;
    first: boolean;
    last: boolean;
  }
}

export interface EmailSetting {
    mailboxId: string;//邮箱ID
    mailboxName: string; //邮箱用户名称
    mailboxAddress: string;//邮箱地址
    description: string;//描述
    updateUserId: string;//更新人
    updateDt: string;//更新时间
}

export type EmailSettingPreUpdate = {
    pkValue: string;
    record: EmailSetting;
}

export type PageControl = {
  size: number;
  page: number;
}

@Injectable({
  providedIn: 'root'
})
export class EmailSettingService {

  http = inject(BaseHttpService);
  baseUrl = "/wcs/mail/mailbox";
  public query(param: PageControl): Observable<EmailSettingQueryResponse> {
    return this.http.get(`${this.baseUrl}/query`, param);
  }
  public getDetail(mailboxId: string): Observable<EmailSetting> {
        return this.http.get(`${this.baseUrl}/viewdetail`,{mailboxId});
  }

  public preAdd(): Observable<void>{
        return this.http.get(`${this.baseUrl}/preadd`, { needSuccessInfo: true });
  }

  public preUpdate(mailboxId: string): Observable<EmailSettingPreUpdate>{
        return this.http.get(`${this.baseUrl}/preupdate`, {mailboxId});
  }

  public create(req: EmailSetting): Observable<void> {
        return this.http.post(`${this.baseUrl}/add`, req, { needSuccessInfo: true });
  }

  public update(req: EmailSetting): Observable<void> {
        return this.http.post(`${this.baseUrl}/update`, req, { needSuccessInfo: true });
  }

  public delete(mailboxId: string): Observable<void> {
        return this.http.delete(`${this.baseUrl}/remove/${encodeURIComponent(mailboxId)}`);
  }
}
