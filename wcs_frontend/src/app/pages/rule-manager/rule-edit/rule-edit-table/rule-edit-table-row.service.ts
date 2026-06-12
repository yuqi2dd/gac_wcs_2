import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { FormModalService } from '@shared/components/form-modal/form-modal.service';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { getRuleEditTableRowFormConfig } from './rule-edit-table-row-form.config';
import { RuleEditTableService } from './rule-edit-table.service';

export interface RuleEditTableRowData {
  ruleKey: string;
  ruleType: string;
  tableName: string;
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
      optionList?: Array<{
        key: string;
        value: string;
        invalidVal: boolean;
        check: boolean;
      }>;
    };
    formElementName: string;
    key: string;
  }>;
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
}

@Injectable({
  providedIn: 'root'
})
export class RuleEditTableRowService {
  private formModalService = inject(FormModalService);
  private ruleEditTableService = inject(RuleEditTableService);

  /**
   * 打开添加行模态框
   */
  openAddRow(data: RuleEditTableRowData, title: string, rowKey: string, refreshCallback?: () => void): Observable<NzSafeAny> {
    // 首先调用 addRowView 获取规则行编辑视图数据
    const request = {
      ruleKey: data.ruleKey,
      ruleType: data.ruleType,
      tableName: data.tableName,
      rowKey: rowKey, // 使用传入的 rowKey（来自第一个行）
      scrolltop: '',
      clientX: '',
      divY: ''
    };

    return new Observable<NzSafeAny>(observer => {
      this.ruleEditTableService.addRowView(request).subscribe({
        next: response => {
          // 使用返回的数据构建表单配置
          const updatedData = {
            ...data,
            condInputs: response.tableView.condInputs || data.condInputs,
            resultInputs: response.tableView.resultInputs || data.resultInputs
          };

          const config = this.buildFormConfig(updatedData);

          const contextData = this.buildContextData(updatedData);
          config.title = title;
          config.extraData = { ...contextData, viewData: response, ruleEditTableService: this.ruleEditTableService, refreshCallback };

          const result$ = this.formModalService.open(config, contextData);
          result$.subscribe({
            next: result => {
              observer.next(result);
              observer.complete();
            },
            error: error => {
              observer.error(error);
            }
          });
        },
        error: error => {
          observer.error(error);
        }
      });
    });
  }

  /**
   * 打开编辑行模态框
   */
  openEditRow(data: RuleEditTableRowData, title: string, rowKey: string): Observable<NzSafeAny> {
    const config = this.buildFormConfig(data);
    const contextData = this.buildContextData(data, rowKey);
    config.title = title;
    return this.formModalService.open(config, contextData);
  }

  /**
   * 构建表单配置
   */
  private buildFormConfig(data: RuleEditTableRowData) {
    return getRuleEditTableRowFormConfig(data);
  }

  /**
   * 构建上下文数据
   */
  private buildContextData(data: RuleEditTableRowData, rowKey?: string) {
    return {
      ruleKey: data.ruleKey,
      ruleType: data.ruleType,
      tableName: data.tableName,
      rowKey: rowKey || '',
      condInputs: data.condInputs,
      resultInputs: data.resultInputs
    };
  }
}
