import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

import { RuleSetEditDetailResponse } from '../../rule-edit/rule-edit-detail/rule-edit-detail.service';

@Injectable({
  providedIn: 'root'
})
export class RulesApproveDetailService {
  http = inject(BaseHttpService);

  getRuleApproveDetailList(ruleType: string): Observable<RuleSetEditDetailResponse> {
    return this.http.post<RuleSetEditDetailResponse>('/ruleset/approve/detail', { ruleType });
  }
}
