import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';
import { EntrustmentTaskQueryRequest, EntrustmentTaskQueryResponse } from '../case-entrustment-setting/case-entrustment-setting-api.service';

@Injectable({ providedIn: 'root' })
export class CaseEntrustmentHandlingApiService {
  private http = inject(BaseHttpService);

  query(req: EntrustmentTaskQueryRequest): Observable<EntrustmentTaskQueryResponse> {
    return this.http.post<EntrustmentTaskQueryResponse>('/case-entrustment-handling/query', req);
  }
}
