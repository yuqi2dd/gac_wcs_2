import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

import { RulesItem } from '../../rule-query/rule-detail-view/rule-detail-view.service';
import { AttributeDefinition, ConditionDefinition } from '../rule-edit-condition/rule-edit-condition.service';
import { NzSafeAny } from 'ng-zorro-antd/core/types';

// 定义请求体接口
export interface RuleSetEditDeployApplyRequest {
  ruleType: string;
  deployMethod: string;
  deployDate?: string;
}

export interface EditEntitiesItem {
  note?: string;
  cls?: string;
  alias?: string;
  attrList: AttributeDefinition[];
}

export interface EditResultsItem {
  note?: string;
  script?: string;
  unit?: string;
}

export interface EditTableItem {
  seq?: number;
  key: string;
  name: string;
  status?: string;
  conditionDefMap?: ConditionDefinition[];
}

export interface RuleSetEditDetailResponse {
  deployMethod?: string;
  preDeployTime?: string;
  modifyInfo: string;
  approveInfo?: string;
  ruleKey: string;
  ruleType?: string;
  note: string;
  description: string;
  status?: string;
  rules: RulesItem[];
  entities: EditEntitiesItem[];
  results: EditResultsItem[];
  tables: EditTableItem[];
  RULE_STATUS_MODIFIED: string;
  RULE_STATUS_DEPLOY: string;
  RULE_STATUS_CANCEL_DEPLOY_APPLIED: string;
  RULE_STATUS_DEPLOY_APPLIED?: string;
  RULE_STATUS_UNMODIFIED?: string;
}

export interface RuleSetEditCreateTableRequest {
  ruleType: string;
  tableNote: string;
}

@Injectable({
  providedIn: 'root'
})
export class RulesEditDetailService {
  http = inject(BaseHttpService);

  /**
   * 编辑规则
   */
  public getRuleEditDetail(ruleType: string, ruleKey: string): Observable<RuleSetEditDetailResponse> {
    return this.http.post<RuleSetEditDetailResponse>(`/ruleset/edit/detail`, { ruleType, ruleKey });
  }
  // 删除决策表
  public getRuleEditDelete(ruleType: string, tableName: string): Observable<RuleSetEditDetailResponse> {
    return this.http.post<RuleSetEditDetailResponse>(`/ruleset/edit/remove-table`, { ruleType, tableName });
  }

  // 创建决策表
  public createTable(request: RuleSetEditCreateTableRequest): Observable<RuleSetEditDetailResponse> {
    return this.http.post<RuleSetEditDetailResponse>('/ruleset/edit/create-table', request);
  }

  /**
   * 取消修改 (重置规则)
   * @param ruleType 规则类型
   */
  reset(ruleType: string): Observable<NzSafeAny> {
    return this.http.post('/rule-engine/reset', { ruleType });
  }

  /**
   * 申请部署
   * @param request 请求体
   */
  deployApply(request: RuleSetEditDeployApplyRequest): Observable<RuleSetEditDetailResponse> {
    return this.http.post('/ruleset/edit/deploy-apply', request);
  }

  /**
   * 取消部署申请
   * @param ruleType 规则类型
   */
  cancelDeployApply(ruleType: string): Observable<RuleSetEditDetailResponse> {
    return this.http.post('/ruleset/edit/cancel-deploy-apply', { ruleType });
  }
}
