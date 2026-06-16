import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';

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
  tableNote: string;
  condDefs: ConditionDefinition[];
  results: ResultDefinition[];
  rows: RowData[];
  editRow?: RowData | null;
  ruleType: string;
  tableName: string;
}

@Injectable({
  providedIn: 'root'
})
export class rulesTableService {
  http = inject(BaseHttpService);

  // 归一化单元格数据
  private normalizeCellData(cell: CellData): CellData {
    return {
      ...cell,
      value: decodeHtmlEntities(cell.value),
      title: cell.title ? decodeHtmlEntities(cell.title) : cell.title
    };
  }

  /**
   * 获取规则列表
   */
  public getRuleTableView(tableName: string, ruleKey: string, ruleType: string): Observable<DecisionTableResponse> {
    return this.http.post<DecisionTableResponse>(`/ruleset/view/table`, { tableName, ruleKey, ruleType }).pipe(
      map(res => ({
        ...res,
        rows: (res.rows ?? []).map(r => ({
          ...r,
          conditionList: (r.conditionList ?? []).map(c => this.normalizeCellData(c)),
          resultList: (r.resultList ?? []).map(c => this.normalizeCellData(c))
        }))
      }))
    );
  }
}
