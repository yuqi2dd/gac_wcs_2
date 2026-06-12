import { HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../../core/services/http/base-http.service';

export interface ruleQueryData {
  rules: rulesItem[];
}

export interface rulesItem {
  seq: string;
  ruleSetName: string;
  curRuleSetSeq: string;
  description: string;
  descriptionEn: string;
  preRuleSetSeq?: string;
  scriptContent?: string;
  descriptionI18N?: string;
  displaySeq?: number;
}

@Injectable({
  providedIn: 'root'
})
export class RulesEditService {
  http = inject(BaseHttpService);

  /**
   * 获取规则编辑列表
   */
  public getRuleEditList(userId: string | number, positionId: string): Observable<ruleQueryData> {
    const httpParams = new HttpParams().set('userId', userId).set('positionId', positionId);
    return this.http.get<ruleQueryData>('/rule-engine/view-rules', { params: httpParams });
  }
}
