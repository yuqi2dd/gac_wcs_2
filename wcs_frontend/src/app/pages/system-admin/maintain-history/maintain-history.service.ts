import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '@core/services/types';

export interface MaintainHistoryRecord {
  logId: string;
  modleType?: string | null;
  operateType?: string | null;
  operator?: string | null;
  operateTime?: string | null;
  content?: string | null;
}

export interface MaintainHistoryQueryParams {
  modleType?: string;
  operateType?: string;
  operator?: string;
}

@Injectable({
  providedIn: 'root'
})
export class MaintainHistoryService {
  private http = inject(BaseHttpService);

  query(param: SearchCommonVO<MaintainHistoryQueryParams>): Observable<PageInfo<MaintainHistoryRecord>> {
    return this.http.post('/maintain-history/query', param);
  }
}
