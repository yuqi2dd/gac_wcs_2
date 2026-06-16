import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '@core/services/types';

export interface SensitiveOperationRecord {
  id: string;
  modelType?: string | null;
  operateType?: string | null;
  operator?: string | null;
  operateTime?: string | null;
  content?: string | null;
}

export interface SensitiveOperationQueryParams {
  modelType?: string;
  operateType?: string;
  operator?: string;
  operateTimeFrom?: string;
  operateTimeTo?: string;
}

@Injectable({
  providedIn: 'root'
})
export class SensitiveOperationService {
  private http = inject(BaseHttpService);

  query(param: SearchCommonVO<SensitiveOperationQueryParams>): Observable<PageInfo<SensitiveOperationRecord>> {
    return this.http.post('/sensitive-operation/query', param);
  }
}
