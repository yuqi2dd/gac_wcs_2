import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

import { ConditionDefinition, EntitiesItem } from '../../rule-edit/rule-edit-condition/rule-edit-condition.service';
import { rulesItem } from '../../rule-edit/rule-edit.service';

export interface RuleInfoData {
  note?: string;
  description?: string;
  curRuleSetSeq?: string;
  modifyInfo?: string;
  rules: RulesItem[];
  ruleKey: string;
  results: rulesItem[];
  tables: TableItem[];
  entities: EntitiesItem[];
  deployMethod?: string;
  ruleType?: string;
  approveInfo?: string;
  deployTime?: string;
  status?: string;
}

export interface RulesItem {
  seq: string;
  ruleSetName: string;
  description: string;
  descriptionEn?: string;
  curRuleSetSeq?: string;
  preRuleSetSeq?: string;
  scriptContent?: string;
  descriptionI18N?: string;
}

export interface TableItem {
  seq: number;
  key: string;
  name: string;
  conditionDefMap: ConditionDefinition[];
}

@Injectable({
  providedIn: 'root'
})
export class RulesDetailService {
  http = inject(BaseHttpService);

  /**
   * 获取规则列表
   */
  public getRuleDetailView(ruleType: string): Observable<RuleInfoData> {
    return this.http.post<RuleInfoData>(`/ruleset/view/detail`, { ruleType });
  }
}
