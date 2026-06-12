import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface ApiResponse {
  entities: EntitiesItem[];
  condDefs: ConditionDefinition[];
  tableNote?: string;
  ruleType?: string;
  tableName?: string;
}

export interface EntitiesItem {
  note?: string;
  cls?: string;
  alias?: string;
  attrList: AttributeDefinition[];
}
export interface AttributeDefinition {
  description: string;
  note: string;
  attr: string;
  unit: string;
  enumKey?: string;
  paramType: ParamType;
  dataType: string;
  entity: Entity;
}

export interface ConditionDefinition {
  seq: string;
  key: string;
  attribute: AttributeDefinition;
}

export interface ParamType {
  note: string;
  operators: string[];
  operatorList: {
    note?: string;
    noParams: true | false;
    operatorKey?: string;
  };
}

export interface Entity {
  note?: string;
  cls?: string;
  alias?: string;
}

@Injectable({
  providedIn: 'root'
})
export class RulesEditConditionService {
  http = inject(BaseHttpService);

  public getRuleEditCondition(ruleType: string, tableName: string): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`/ruleset/edit/table-condition-def`, { ruleType, tableName });
  }

  public getRuleAddCondition(ruleType: string, tableName: string, attrName: string, itemNote?: string, attrNote?: string): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`/ruleset/edit/add-condition-def`, { ruleType, tableName, attrName, itemNote, attrNote });
  }

  public getRuleDeleteCondition(ruleType: string, tableName: string, conditionKey: string): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`/ruleset/edit/remove-condition-def`, { ruleType, tableName, conditionKey });
  }

  public getRuleConditionUp(ruleType: string, tableName: string, conditionKey: string): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`/ruleset/edit/condition-def-up`, { ruleType, tableName, conditionKey });
  }

  public getRuleConditionDown(ruleType: string, tableName: string, conditionKey: string): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`/ruleset/edit/condition-def-down`, { ruleType, tableName, conditionKey });
  }
}
