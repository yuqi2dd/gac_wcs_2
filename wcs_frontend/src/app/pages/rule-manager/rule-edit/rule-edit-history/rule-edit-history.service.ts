import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface ruleQueryData {
  rules: rulesItem[];
  ruleType: string;
}

export interface rulesItem {
  seq: string;
  ruleSetName: string;
  deployMethod?: string;
  deployTime?: string;
  modifyUser?: string;
  approveUser?: string;
  curRuleSetSeq: string;
}

@Injectable({
  providedIn: 'root'
})
export class RuleEditHistoryService {
  http = inject(BaseHttpService);

  /**
   * 获取规则列表
   */
  public getRuleEditHistory(ruleKey: string): Observable<ruleQueryData> {
    return this.http.post<ruleQueryData>('/ruleset/edit/historied-rules', { ruleKey });
  }
}
