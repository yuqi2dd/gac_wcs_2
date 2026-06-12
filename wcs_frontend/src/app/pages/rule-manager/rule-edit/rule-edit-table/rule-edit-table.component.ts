import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, inject, signal, OnInit, viewChild, ChangeDetectorRef } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { AntTableConfig, AntTableComponent } from '@app/shared/components/ant-table/ant-table.component';
import { CardTableWrapComponent } from '@app/shared/components/card-table-wrap/card-table-wrap.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { decodeHtmlEntities } from '@app/utils/format';
import { I18nService } from '@core/services/common/i18n.service';
import { TabService } from '@core/services/common/tab.service';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzSpinModule } from 'ng-zorro-antd/spin';

import { RuleEditTableRowService } from './rule-edit-table-row.service';
import { RuleEditTableService, RuleSetEditViewTableRequest, RuleSetEditViewTableResponse } from './rule-edit-table.service';

/**
 * 规则编辑表格页面，负责按规则类型加载动态条件列、结果列并维护行级编辑操作。
 */
@Component({
  selector: 'app-rule-edit-table',
  templateUrl: './rule-edit-table.component.html',
  styleUrl: './rule-edit-table.component.less',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, TranslatePipe, NzSpinModule, NzButtonModule, NzInputModule, FormsModule, ReactiveFormsModule, AntTableComponent, CardTableWrapComponent]
})
export class RuleEditTableComponent implements OnInit {
  tableName = signal<string>('');
  ruleKey = signal<string>('');
  ruleType = signal<string>('');

  readonly operationTpl = viewChild.required<NzSafeAny>('operationTpl');

  loading = signal<boolean>(false);
  copyRowKey = signal<string>('');
  tableNote = signal<string>('');
  tableNoteValue = signal<string>('');
  tableConfig = signal<AntTableConfig>({ headers: [], total: 0, showCheckbox: false, showPagination: false, loading: false, pageIndex: 1, pageSize: 10 });

  private message = inject(NzMessageService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private ruleEditTableService = inject(RuleEditTableService);
  private ruleEditTableRowService = inject(RuleEditTableRowService);
  private cdr = inject(ChangeDetectorRef);
  private tabService = inject(TabService);

  i18nService = inject(I18nService);

  decTableData = signal<NzSafeAny[]>([]);
  apiResponseData = signal<RuleSetEditViewTableResponse | null>(null);

  ngOnInit(): void {
    this.tableNoteValue.set('');

    this.route.queryParams.subscribe(params => {
      const tableName = params['tableName'] || '';
      const ruleKey = params['ruleKey'] || '';
      const ruleType = params['ruleType'] || '';

      this.tableName.set(tableName);
      this.ruleKey.set(ruleKey);
      this.ruleType.set(ruleType);

      if (ruleKey && ruleType && tableName) {
        this.getViewTable(tableName, ruleKey, ruleType);
      } else {
        this.message.error(this.i18nService.translate('缺少必要参数'));
        this.loading.set(false);
      }
    });
  }

  /**
   * 根据路由参数加载决策表数据，并在数据返回后绑定操作列模板。
   */
  getViewTable(tableName: string, ruleKey: string, ruleType: string, scrolltop?: string): void {
    this.loading.set(true);
    const request: RuleSetEditViewTableRequest = {
      ruleKey,
      ruleType,
      tableName,
      scrolltop
    };

    this.ruleEditTableService
      .getViewTable(request)
      .pipe(
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: response => {
          this.apiResponseData.set(response);
          const tableNote = response.tableNote && response.tableNote.trim() !== '' ? response.tableNote.trim() : '';
          this.tableNote.set(tableNote);
          this.tableNoteValue.set(tableNote);
          this.generateTableConfig(response);
          this.flattenTableData(response);

          // 操作列模板依赖视图渲染完成，延后绑定可避免模板引用为空。
          setTimeout(() => {
            const operationColumn = this.tableConfig().headers.find(f => f.field === 'operationTpl');
            if (operationColumn && this.operationTpl) {
              operationColumn.tdTemplate = this.operationTpl();
              this.cdr.detectChanges();
            }
          });
        },
        error: _error => {
          this.message.error(this.i18nService.translate('获取表格数据失败'));
        }
      });
  }

  private generateTableConfig(data: RuleSetEditViewTableResponse): void {
    if (!data) {
      this.tableConfig.set({ headers: [], total: 0, showCheckbox: false, showPagination: false, loading: false, pageIndex: 1, pageSize: 10 });
      return;
    }

    const headers: AntTableConfig['headers'] = [];

    headers.push({
      title: '#',
      field: 'seq',
      width: 80,
      tdClassFn: (row: NzSafeAny) => (row.statusCode === 'delete' ? ['deleted-row'] : [])
    });

    // 条件列和结果列由后端定义顺序，前端按 key 映射单元格，避免列错位。
    if (data.condDefs && data.condDefs.length > 0) {
      data.condDefs.forEach((condDef: NzSafeAny, index: number) => {
        const fieldName = `condition_${index}`;
        const title = this.i18nService.translate(condDef.attribute.note);
        headers.push({
          title: title,
          field: fieldName,
          show: true,
          tdClassFn: (row: NzSafeAny) => (row.statusCode === 'delete' ? ['deleted-row'] : [])
        });
      });
    }

    if (data.results && data.results.length > 0) {
      data.results.forEach((resultDef: NzSafeAny, index: number) => {
        const fieldName = `result_${index}`;
        const title = this.i18nService.translate(resultDef.note);
        headers.push({
          title: title,
          field: fieldName,
          show: true,
          thClassList: ['result-column-highlight'],
          tdClassFn: (row: NzSafeAny) => (row.statusCode === 'delete' ? ['deleted-row', 'result-column-highlight'] : ['result-column-highlight'])
        });
      });
    }

    headers.push({
      title: this.i18nService.translate('操作'),
      field: 'operationTpl',
      tdTemplate: this.operationTpl(),
      tdClassFn: (row: NzSafeAny) => (row.statusCode === 'delete' ? ['deleted-row'] : [])
    });

    const config = {
      headers: headers,
      total: data.rows.length,
      showCheckbox: false,
      showPagination: false,
      loading: false,
      pageIndex: 1,
      pageSize: 10,
      isNormalTable: true
    };

    this.tableConfig.set(config);
  }

  private flattenTableData(data: RuleSetEditViewTableResponse): void {
    const flatData = data.rows.map((rowItem, _rowIndex) => {
      const flatRow: { [key: string]: NzSafeAny } = {
        seq: rowItem.row.seq,
        rowKey: rowItem.row.key,
        statusCode: rowItem.row.statusCode || 'normal'
      };

      // 按condDefs顺序映射，用condDef.key精确查找对应Cell，避免列错位
      const conditionMap = (rowItem.row as NzSafeAny).conditionCellMap || {};
      if (data.condDefs && data.condDefs.length > 0) {
        data.condDefs.forEach((condDef: NzSafeAny, index: number) => {
          const conditionCell = conditionMap[condDef.key];
          if (conditionCell && conditionCell.value !== undefined) {
            const operator = conditionCell.operator?.note || '';
            const value = conditionCell.value || '';
            const decodedOperator = decodeHtmlEntities(operator);
            // 当操作符是 "None" 时，显示空白
            if (decodedOperator === 'None' || decodedOperator === 'none') {
              flatRow[`condition_${index}`] = null;
            } else {
              const displayValue = decodedOperator && value ? `${decodedOperator} ${value}` : decodedOperator || value;
              flatRow[`condition_${index}`] = displayValue.trim() ? displayValue : null;
            }
          }
        });
      }

      // 按results顺序映射，用resultDef.key精确查找对应Cell，避免列错位
      const resultMap = (rowItem.row as NzSafeAny).resultCellMap || {};
      if (data.results && data.results.length > 0) {
        data.results.forEach((resultDef: NzSafeAny, index: number) => {
          const resultCell = resultMap[resultDef.key];
          if (resultCell && resultCell.value !== undefined) {
            const value = resultCell.value || '';
            flatRow[`result_${index}`] = value && value.trim() ? decodeHtmlEntities(value) : null;
          }
        });
      }

      return flatRow;
    });

    this.decTableData.set(flatData);
  }

  /**
   * 打开新增规则行弹窗；首行 rowKey 用于后端确定新增位置。
   */
  onAddRow(): void {
    const tableData = this.decTableData();
    const firstRowKey = tableData && tableData.length > 0 ? tableData[0].rowKey : '';

    const data = {
      ruleKey: this.ruleKey(),
      ruleType: this.ruleType(),
      tableName: this.tableName(),
      condInputs: this.apiResponseData()?.condInputs || [],
      resultInputs: this.apiResponseData()?.resultInputs || []
    };

    const refreshCallback = (): void => {
      this.getViewTable(this.tableName(), this.ruleKey(), this.ruleType());
      this.message.success(this.i18nService.translate('添加成功'));
    };

    this.ruleEditTableRowService.openAddRow(data, this.i18nService.translate('新增规则行'), firstRowKey, refreshCallback).subscribe({
      error: _error => {
        this.message.error(this.i18nService.translate('添加失败'));
      }
    });
  }

  onCopyRow(rowKey: string): void {
    this.copyRowKey.set(rowKey);
    this.message.success(this.i18nService.translate('复制成功'));
  }

  onPasteRow(seq: string, rowKey: string): void {
    const copyKey = this.copyRowKey();
    if (!copyKey) {
      this.message.error(this.i18nService.translate('请选择要复制的行'));
      return;
    }

    const request = {
      ruleKey: this.ruleKey(),
      ruleType: this.ruleType(),
      tableName: this.tableName(),
      copyKey,
      pasteKey: rowKey,
      pasteSeq: seq
    };

    this.ruleEditTableService.onPasteRow(request).subscribe({
      next: response => {
        this.copyRowKey.set(response.copyRowKey);
        this.getViewTable(this.tableName(), this.ruleKey(), this.ruleType());
        this.message.success(this.i18nService.translate('粘贴成功'));
      },
      error: () => {
        this.message.error(this.i18nService.translate('粘贴失败'));
      }
    });
  }

  onRecoverRow(rowKey: string): void {
    const request = {
      ruleKey: this.ruleKey(),
      ruleType: this.ruleType(),
      tableName: this.tableName(),
      rowKey
    };

    this.ruleEditTableService.recoverRow(request).subscribe({
      next: () => {
        this.getViewTable(this.tableName(), this.ruleKey(), this.ruleType());
        this.message.success(this.i18nService.translate('恢复成功'));
      },
      error: () => {
        this.message.error(this.i18nService.translate('恢复失败'));
      }
    });
  }

  onModifyTableName(newTableName: string): void {
    if (!newTableName.trim()) {
      this.message.error(this.i18nService.translate('请输入表格名称'));
      return;
    }

    const request = {
      ruleKey: this.ruleKey(),
      ruleType: this.ruleType(),
      tableName: this.tableName(),
      tableNote: newTableName
    };

    this.ruleEditTableService.modifyTableName(request).subscribe({
      next: () => {
        this.tableNote.set(newTableName);
        this.getViewTable(this.tableName(), this.ruleKey(), this.ruleType());
        this.message.success(this.i18nService.translate('修改表名成功'));
      },
      error: () => {
        this.message.error(this.i18nService.translate('修改表名失败'));
      }
    });
  }

  backToRuleEditDetail(): void {
    const currentPath = this.router.url;
    const tabList = this.tabService.getTabArray();
    const currentIndex = this.tabService.findIndex(currentPath);
    const detailTab = tabList.find(tab => tab.path.includes('/default/rule-manager/rule-edit-detail'));

    if (currentIndex >= 0 && tabList.length > 1) {
      this.tabService.delTab(tabList[currentIndex], currentIndex);
    }

    if (detailTab?.path) {
      this.router.navigateByUrl(detailTab.path);
      return;
    }

    const responseData = this.apiResponseData();
    this.router.navigate(['/default/rule-manager/rule-edit-detail'], {
      queryParams: {
        ruleType: responseData?.ruleType || this.ruleType(),
        ruleKey: responseData?.ruleKey || this.ruleKey()
      }
    });
  }
}
