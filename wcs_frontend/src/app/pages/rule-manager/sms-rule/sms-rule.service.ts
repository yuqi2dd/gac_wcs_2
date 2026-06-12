import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface SmsRuleListResponse {
  table: {
    tableId: string;
    tableName: string;
    tableType: string;
    modifyTime: string;
    rowList: SmsRuleRowInfo[];
  };
  conDef: SmsRuleConDef[];
  rows: SmsRuleRowData[];
}

export interface SmsRuleRowInfo {
  rowId: string;
  rowResult: string;
  rowResultName: string;
  obType: string;
  whereSql: string;
  modifyTime: string;
  createTime: string;
}

export interface SmsRuleConDef {
  name: string;
  columnName: string;
  des: string;
  endes: string;
  type: string;
  operators: string[];
  singleLength: string;
  need: boolean;
}

export interface SmsRuleRowData {
  row: SmsRuleRowInfo;
  cols: Record<string, SmsRuleCol>;
}

export interface SmsRuleCol {
  columnId: string;
  tableId: string;
  rowId: string;
  columnName: string;
  columnType: string;
  columnOperator: string;
  columnValue: string;
}

export interface SmsRuleItem {
  rowId: string;
  riskLevel: string;
  overdueDays: string;
  sensitiveCustomerFlag?: string;
  nationality?: string;
  cardType?: string;
  applicationScore?: string;
  behaviorScore?: string;
  balanceAmount?: string;
  resultKey: string;
  resultName?: string;
  displaySeq?: number;
}

@Injectable({
  providedIn: 'root'
})
export class SmsRuleService {
  private http = inject(BaseHttpService);

  getSmsRuleList(tableId: string): Observable<SmsRuleListResponse> {
    return this.http.get<SmsRuleListResponse>(`/sms/dataselector/table/${tableId}`);
  }

  deleteRow(rowId: string): Observable<void> {
    return this.http.delete<void>(`/sms/dataselector/row/${rowId}`);
  }
}
