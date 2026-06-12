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
export class RulesQueryService {
  http = inject(BaseHttpService);

  /**
   * 获取规则列表
   */
  public getRuleQueryList(userId: string | number, positionId: string): Observable<ruleQueryData> {
    const httpParams = new HttpParams().set('userId', userId).set('positionId', positionId);
    return this.http.get<ruleQueryData>('/rule-engine/view-rules', { params: httpParams });
  }

  /**
   * 导出案件查询结果
   * @param params - 查询参数（与列表查询相同）
   * @returns Blob 对象
   */
  // public exportRuleQueryList(params: SearchCommonVO<any>): Observable<Blob> {
  //   return this.http.downLoadWithBlob('/rule-manager/rule-query/export', params, {
  //     needSuccessInfo: false
  //   });
  // }
}
