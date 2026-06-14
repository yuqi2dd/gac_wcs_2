import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '@app/core/services/types';

export interface LogonHisQueryParams {
  userId?: string;
  clientIp?: string;
  loginTimeStart?: string;
  loginTimeEnd?: string;
}

export interface LogonHisRecord {
  logonEntityId: number;
  userId: string;
  clientIp: string | null;
  loginTime: string | null;
  logoutTime: string | null;
  logoutType: string | null;
  loginResult: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class LogonHisService {
  private readonly http = inject(BaseHttpService);

  query(param: SearchCommonVO<LogonHisQueryParams>): Observable<PageInfo<LogonHisRecord>> {
    return this.http.post('/logon-his/query', param);
  }
}
