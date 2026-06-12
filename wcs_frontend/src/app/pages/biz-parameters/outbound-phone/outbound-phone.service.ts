import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { PageInfo, SearchCommonVO  } from '@app/core/services/types';
import { BaseHttpService } from '@app/core/services/http/base-http.service';

interface AgentPhoneQueryResponse {
  pager: {
    items: AgentPhone[];
      // items: T[];
    total: number;
    page: number;
    size: number;
    pages: number;
    first: boolean;
    last: boolean;
  };
}
export interface AgentPhone {
    sapId: string;
    phoneNo: string;
    isValid: string;
    updateUserId: string;
    updateDt: string;
}


export type AgentPhoneDetail = {
    agentPhone: AgentPhone
}

export type PageControl = {
  size: number;
  page: number;
}

@Injectable({
  providedIn: 'root'
})
export class OutboundPhoneService {

  http = inject(BaseHttpService);

  public getOutboundPhone(param: PageControl): Observable<AgentPhoneQueryResponse> {
    return this.http.get(`/wcs/agentphone/agentphone/view-list`, param);
  }
  public getDetail(sapId: string): Observable<AgentPhoneDetail> {
        return this.http.get(`/wcs/agentphone/agentphone/view-detail`,{sapId: sapId});
  }

  public preAdd(): Observable<AgentPhone>{
        return this.http.get('/wcs/agentphone/agentphone/pre-add', { needSuccessInfo: true });
  }

  public preUpdate(sapId: string): Observable<AgentPhoneDetail>{
        return this.http.get(`/wcs/agentphone/agentphone/pre-update`, {sapId: sapId});
  }

  public create(req: AgentPhone): Observable<void> {
        return this.http.post('/wcs/agentphone/agentphone/add', req, { needSuccessInfo: true });
      }

  public update(req: AgentPhone): Observable<void> {
        return this.http.post(`/wcs/agentphone/agentphone/update`, req, { needSuccessInfo: true });
      }

  public delete(sapId: string): Observable<void> {
        return this.http.delete(`/wcs/agentphone/agentphone/remove`,  {sapId: sapId}, { needSuccessInfo: true });
      }


}
