import { Injectable, inject } from '@angular/core';
import { Observable, Timestamp } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface RuleApproveListResponse {
  rules: RuleApproveItem[];
}

export type RuleApproveListData = RuleApproveItem[] | RuleApproveListResponse;

export interface RuleApproveItem {
  seq: string;
  ruleSetName: string;
  description: string;
  descriptionEn?: string;
  curRuleSetSeq: string;
  preRuleSetSeq: string;
  scriptContent?: string;
  ruleSets?: {
    seq: string;
    deployMethod: string;
    deployTime: Timestamp<number>;
    preDeployTime: Timestamp<number>;
    modifyUser: string;
    modifyTime: Timestamp<number>;
    approveUser: string;
    approveTime: Timestamp<number>;
  };
  displaySeq?: number;
}

@Injectable({
  providedIn: 'root'
})
export class RuleApproveService {
  private http = inject(BaseHttpService);

  getRuleApproveList(): Observable<RuleApproveListData> {
    return this.http.post<RuleApproveListData>('/ruleset/approve/rules');
  }
}
