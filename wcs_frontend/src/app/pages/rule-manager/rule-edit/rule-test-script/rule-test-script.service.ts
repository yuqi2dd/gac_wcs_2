import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';
import { decodeHtmlEntities } from '@utils/format';

export interface CellData {
  value: string;
  invalidVal: boolean;
  title?: string;
}

export interface RowData {
  row: {
    key: string;
    seq: number;
  };
  conditionList: CellData[];
  resultList: CellData[];
}

export interface ConditionDefinition {
  attribute: {
    note: string;
  };
}

export interface ResultDefinition {
  note: string;
}

export interface DecisionTableResponse {
  resultError: string;
  tableNote: string;
  condDefs: ConditionDefinition[];
  results: ResultDefinition[];
  rows: RowData[];
  editRow?: RowData | null;
  ruleType: string;
  tableName: string;
}

export interface RuleSetApproveViewScriptRequest {
  ruleType: string;
}

export interface RuleTestScriptColumn {
  code?: string;
  name: string;
  value: number;
  note?: string;
  title?: string;
}

export interface RuleTestScriptDataSource {
  [key: string]: unknown;
}

export interface RuleTestScriptRow {
  caseSumNew?: RuleTestScriptDataSource;
  caseSumNewJoin?: RuleTestScriptDataSource;
  [key: string]: unknown;
}

export interface RuleSetApproveViewScriptResponse {
  content: string;
  resultError: string;
  resultEmpty?: boolean | string | number | null;
  result: RuleTestScriptRow[] | string;
  headerList: string[] | string;
  contentList: RuleTestScriptColumn[] | string;
  resultList: RuleTestScriptColumn[] | string;
}

@Injectable({
  providedIn: 'root'
})
export class RulesTestScriptService {
  http = inject(BaseHttpService);

  private normalizeCellData(cell: CellData): CellData {
    return {
      ...cell,
      value: decodeHtmlEntities(cell.value),
      title: cell.title ? decodeHtmlEntities(cell.title) : cell.title
    };
  }

  public getRuleTestScript(ruleType: string): Observable<RuleSetApproveViewScriptResponse> {
    return this.http.post<RuleSetApproveViewScriptResponse>(`/ruleset/edit/script`, { ruleType });
  }
}
