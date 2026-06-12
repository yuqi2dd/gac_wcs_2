export interface RuleSetEditViewTableRequest {
  ruleKey: string;
  ruleType: string;
  tableName: string;
  scrolltop?: string;
}

export interface RuleSetEditViewTableResponse {
  ruleKey: string;
  ruleType: string;
  tableName?: string;
  colSize?: string;
  tableNote: string;
  // 列定义
  condDefs: Array<{
    seq: string;
    key: string;
    attribute: {
      description: string;
      note: string;
      attr: string;
    };
  }>;
  results: Array<{
    seq: string;
    key: string;
    description: string;
    note: string;
  }>;
  // 输入定义
  resultInputs: Array<{
    resultDef: {
      seq: string;
      key: string;
      description: string;
      note: string;
    };
    inputBox: {
      name: string;
      key: string;
      optionList: Array<{
        key: string;
        value: string;
        invalidVal: boolean;
        check: boolean;
      }>;
      htmlForm?: string;
    };
    formElementName: string;
    key: string;
  }>;
  condInputs: Array<{
    conditionDef: {
      seq: string;
      key: string;
      attribute: {
        description: string;
        note: string;
        attr: string;
      };
      paramType: {
        note: string;
        operatorList: Array<{
          note: string;
          operatorKey: string;
          noParams: boolean;
        }>;
      };
    };
    selectBox: {
      name: string;
      optionList: Array<{
        key: string;
        value: string;
        invalidVal: boolean;
        check: boolean;
      }>;
      htmlForm?: string;
    };
    inputBox: {
      name: string;
      htmlForm?: string;
    };
    formElementName: string;
    key: string;
  }>;
  rows: Array<{
    row: {
      seq: string;
      key: string;
      statusCode: string;
      conditionCellMap?: Record<
        string,
        {
          conditionDef: {
            seq: string;
            key: string;
            attribute: {
              description: string;
              note: string;
              attr: string;
            };
          };
          operator?: {
            note: string;
            noParams: boolean;
            operatorKey: string;
          };
          value: string;
          key: string;
          seq: string;
        }
      >;
      resultCellMap?: Record<
        string,
        {
          resultDef: {
            seq: string;
            key: string;
            description: string;
            note: string;
          };
          value: string;
          key: string;
          seq: string;
        }
      >;
    };
  }>;
  scrolltop?: string;
  copyRowKey?: string;
}

export interface RuleSetEditRecoverRowRequest {
  ruleKey: string;
  ruleType: string;
  tableName: string;
  rowKey?: string;
  scrolltop?: string;
  clientX?: string;
  divY?: string;
}

export interface RuleSetEditRowViewRequest {
  ruleKey: string;
  ruleType: string;
  tableName: string;
  rowKey: string;
  scrolltop?: string;
  clientX?: string;
  divY?: string;
}

export interface RuleSetEditRowViewResponse {
  tableView: RuleSetEditViewTableResponse;
  editRow: {};
  clientX?: string;
  divY?: string;
}

export interface RuleSetEditModifyTableNameRequest {
  ruleKey: string;
  ruleType: string;
  tableName: string;
  tableNote: string;
  scrolltop?: string;
}

export interface RuleSetEditRowDataRequest {
  ruleKey: string;
  ruleType: string;
  tableName: string;
  rowKey?: string;
  scrolltop?: string;
  paramMap: Record<string, string[]>;
}

export interface RuleSetEditCopyRowRequest {
  ruleKey: string;
  ruleType: string;
  tableName: string;
  copyKey: string;
  pasteKey: string;
  pasteSeq: string;
  scrolltop?: string;
}

export interface RuleSetEditCopyRowResponse {
  ruleKey: string;
  ruleType: string;
  tableName: string;
  copyRowKey: string;
}

export interface RuleSetEditCopyRowRequest {
  ruleKey: string;
  ruleType: string;
  tableName: string;
  copyKey: string;
  pasteKey: string;
  pasteSeq: string;
  scrolltop?: string;
}

import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '../../../../core/services/http/base-http.service';

@Injectable({
  providedIn: 'root'
})
export class RuleEditTableService {
  http = inject(BaseHttpService);

  /**
   * 获取规则编辑表格视图
   */
  public getViewTable(request: RuleSetEditViewTableRequest): Observable<RuleSetEditViewTableResponse> {
    return this.http.post<RuleSetEditViewTableResponse>('/ruleset/edit/table', request);
  }

  /**
   * 恢复已删除规则行
   */
  public recoverRow(request: RuleSetEditRecoverRowRequest): Observable<RuleSetEditViewTableResponse> {
    return this.http.post<RuleSetEditViewTableResponse>('/ruleset/edit/recover-row', request);
  }

  public addRowView(request: RuleSetEditRowViewRequest): Observable<RuleSetEditRowViewResponse> {
    return this.http.post<RuleSetEditRowViewResponse>('/ruleset/edit/edit-row-view', request);
  }
  /**
   * 新增规则行submit
   */
  public addRow(request: RuleSetEditRowDataRequest): Observable<RuleSetEditViewTableResponse> {
    return this.http.post<RuleSetEditViewTableResponse>('/ruleset/edit/add-row', request);
  }

  /**
   * 修改规则表名称
   */
  public modifyTableName(request: RuleSetEditModifyTableNameRequest): Observable<RuleSetEditViewTableResponse> {
    return this.http.post<RuleSetEditViewTableResponse>('/ruleset/edit/modify-table-name', request);
  }

  /**
   * 复制表格行
   */
  public onPasteRow(request: RuleSetEditCopyRowRequest): Observable<RuleSetEditCopyRowResponse> {
    return this.http.post<RuleSetEditCopyRowResponse>('/ruleset/edit/copy-row', request);
  }
}
