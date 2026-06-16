import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

export interface SelectorCondition {
  name: string;
  columnName: string;
  des: string;
  endes: string;
  type: string;
  need: boolean;
  operators: string[];
  singleLength: string;
}

export interface DataSelectorColumn {
  columnOperator: string;
  columnValue: string;
}

export interface DataSelectorTable {
  tableId: string;
  tableName: string;
  tableType: string;
}

export interface DataSelectorRow {
  rowId: string;
  rowResult: string;
}

export interface DataSelectorRowInitResponse {
  token: string;
  resultList: NzSafeAny[];
  table: DataSelectorTable;
  conDef: SelectorCondition[];
}

export interface DataSelectorRowEditInitResponse {
  token: string;
  resultList: NzSafeAny[];
  table: DataSelectorTable;
  row: DataSelectorRow;
  cols: Record<string, DataSelectorColumn>;
  conDef: SelectorCondition[];
}

export interface DataSelectorRowSaveRequest {
  token: string;
  tableId: string;
  obType: string;
  rowResult: string;
  rowResultName: string;
  conditionValues: Record<string, string>;
  conditionOperators: Record<string, string>;
}

export interface DataSelectorTableViewResponse {
  // Define response structure as needed
}

@Injectable({
  providedIn: 'root'
})
export class SmsRuleConditionService {
  private http = inject(BaseHttpService);

  getPreAddData(tableId: string): Observable<DataSelectorRowInitResponse> {
    return this.http.get<DataSelectorRowInitResponse>(`/sms/dataselector/table/${tableId}/pre-add-row`);
  }

  getPreUpdateData(tableId: string, rowId: string): Observable<DataSelectorRowEditInitResponse> {
    return this.http.get<DataSelectorRowEditInitResponse>(`/sms/dataselector/table/${tableId}/row/${rowId}/pre-update`);
  }

  addRow(data: DataSelectorRowSaveRequest): Observable<DataSelectorTableViewResponse> {
    return this.http.post<DataSelectorTableViewResponse>('/sms/dataselector/row', data);
  }

  updateRow(rowId: string, data: DataSelectorRowSaveRequest): Observable<DataSelectorTableViewResponse> {
    return this.http.put<DataSelectorTableViewResponse>(`/sms/dataselector/row/${rowId}`, data);
  }
}
