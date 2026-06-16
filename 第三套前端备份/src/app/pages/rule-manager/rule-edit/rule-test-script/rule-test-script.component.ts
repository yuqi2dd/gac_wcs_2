import { CommonModule, DatePipe } from '@angular/common';
import { Component, ChangeDetectionStrategy, inject, input, signal, OnInit, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';

import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';
import { decodeHtmlEntities } from '@utils/format';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NZ_MODAL_DATA } from 'ng-zorro-antd/modal';
import { NzSpinModule } from 'ng-zorro-antd/spin';
import { NzTableModule } from 'ng-zorro-antd/table';

import { RulesTestScriptService, RuleSetApproveViewScriptResponse, RuleTestScriptColumn, RuleTestScriptDataSource, RuleTestScriptRow } from './rule-test-script.service';

@Component({
  selector: 'app-rule-test-script',
  templateUrl: './rule-test-script.component.html',
  styleUrl: './rule-test-script.component.less',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, TranslatePipe, NzSpinModule, NzTableModule, NzInputModule, NzButtonModule, FormsModule],
  providers: [DatePipe]
})
export class RuleTestScriptComponent implements OnInit {
  ruleType = input<string>('');
  private modalData = inject<{ apiData?: RuleSetApproveViewScriptResponse; ruleType?: string } | null>(NZ_MODAL_DATA, {
    optional: true
  });

  loading = signal<boolean>(false);
  private message = inject(NzMessageService);
  private RulesTestScriptService = inject(RulesTestScriptService);
  private i18nService = inject(I18nService);
  private cdr = inject(ChangeDetectorRef);
  private datePipe = inject(DatePipe);

  scriptContent = signal<string>('');
  checkResult = signal<string>('');
  showResultTable = signal<boolean>(false);

  headerList = signal<string[]>([]);
  contentList = signal<RuleTestScriptColumn[]>([]);
  resultList = signal<RuleTestScriptColumn[]>([]);
  resultValue = signal<RuleTestScriptRow[]>([]);

  ngOnInit(): void {
    const modalResponse = this.modalData?.apiData;
    if (modalResponse) {
      this.applyResponse(modalResponse);
      return;
    }

    const ruleType = this.ruleType() || this.modalData?.ruleType || '';
    if (ruleType) {
      this.viewScript(ruleType);
    } else {
      this.message.error(this.i18nService.translate('缺少规则编号或规则类型'));
    }
  }

  viewScript(ruleType: string): void {
    this.loading.set(true);
    this.RulesTestScriptService.getRuleTestScript(ruleType)
      .pipe(
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: (response: RuleSetApproveViewScriptResponse) => {
          this.applyResponse(response);
        },
        error: () => {
          this.message.error(this.i18nService.translate('加载规则信息失败'));
        }
      });
  }

  readonly fixedCustomerNameLabel = '客户姓名';
  readonly fixedCaseIdLabel = '账户号';

  formatDate(dateValue: string | number | Date): string {
    if (!dateValue) return '';
    return this.datePipe.transform(dateValue, 'yyyy-MM-dd HH:mm:ss') || '';
  }

  getCustomerName(row: RuleTestScriptRow): string {
    return this.getNestedValue(row.caseSumNew, 'customerName');
  }

  getCaseId(row: RuleTestScriptRow): string {
    return this.getNestedValue(row.caseSumNew, 'caseId');
  }

  getHeaderI18nKey(index: number): string {
    return this.headerList()[index] || '';
  }

  isResultHeaderByIndex(index: number): boolean {
    return index >= this.contentList().length;
  }

  getContentCellValue(item: RuleTestScriptRow, column: RuleTestScriptColumn): string {
    if (!item || !column?.name) return '';

    const columnValue = Number(column.value);
    if (columnValue === 1) {
      return this.getNestedValue(item.caseSumNew, column.name);
    }

    if (columnValue === 2) {
      return this.getNestedValue(item.caseSumNewJoin, column.name);
    }

    return '';
  }

  getResultCellValue(item: RuleTestScriptRow, column: RuleTestScriptColumn): string {
    if (!item || !column?.name) return '';

    const columnValue = Number(column.value);

    if (columnValue === 1) {
      return this.getNestedValue(item.caseSumNew, column.name);
    }

    if (columnValue === 2) {
      const rawValue = this.getDataSource(item, 2)?.[column.name];
      if (rawValue === null || rawValue === undefined) {
        return '';
      }

      if (column.name === 'caseDeadEndDate') {
        return this.formatDate(rawValue as string | number | Date);
      }

      return String(rawValue);
    }

    if (columnValue === 3) {
      return this.getNestedValue(item, column.name);
    }

    return '';
  }

  private getNestedValue(dataSource: RuleTestScriptDataSource | RuleTestScriptRow | undefined, fieldName: string): string {
    if (!dataSource || !fieldName) return '';

    const rawValue = dataSource[fieldName];
    if (rawValue === null || rawValue === undefined) return '';

    return String(rawValue);
  }

  private applyResponse(response: RuleSetApproveViewScriptResponse): void {
    const normalizedHeaderList = this.normalizeHeaderList(response.headerList);
    const normalizedContentList = this.normalizeColumnList(response.contentList);
    const normalizedResultList = this.normalizeColumnList(response.resultList);
    const normalizedRows = this.normalizeRows(response.result);

    this.scriptContent.set(decodeHtmlEntities(response.content || ''));
    this.checkResult.set(decodeHtmlEntities(response.resultError || ''));
    this.showResultTable.set(this.shouldShowResultTable(response.resultEmpty, normalizedHeaderList.length, normalizedRows.length));

    this.headerList.set(normalizedHeaderList);
    this.contentList.set(normalizedContentList);
    this.resultList.set(normalizedResultList);
    this.resultValue.set(normalizedRows);
    this.cdr.detectChanges();
  }

  private normalizeHeaderList(headerList: RuleSetApproveViewScriptResponse['headerList']): string[] {
    if (Array.isArray(headerList)) {
      return headerList;
    }

    if (typeof headerList === 'string') {
      try {
        const parsed = JSON.parse(headerList) as string[];
        return Array.isArray(parsed) ? parsed : [];
      } catch {
        return [];
      }
    }

    return [];
  }

  private normalizeColumnList(columnList: RuleSetApproveViewScriptResponse['contentList'] | RuleSetApproveViewScriptResponse['resultList']): RuleTestScriptColumn[] {
    if (Array.isArray(columnList)) {
      return columnList;
    }

    if (typeof columnList === 'string') {
      try {
        const parsed = JSON.parse(columnList) as RuleTestScriptColumn[];
        return Array.isArray(parsed) ? parsed : [];
      } catch {
        return [];
      }
    }

    return [];
  }

  private normalizeRows(result: RuleSetApproveViewScriptResponse['result']): RuleTestScriptRow[] {
    if (Array.isArray(result)) {
      return result;
    }

    if (typeof result === 'string') {
      try {
        const parsed = JSON.parse(result) as RuleTestScriptRow[];
        return Array.isArray(parsed) ? parsed : [];
      } catch {
        return [];
      }
    }

    return [];
  }

  private isResultEmpty(resultEmpty: RuleSetApproveViewScriptResponse['resultEmpty']): boolean {
    if (typeof resultEmpty === 'boolean') return resultEmpty;
    if (typeof resultEmpty === 'number') return resultEmpty === 1;
    if (typeof resultEmpty === 'string') {
      const normalized = resultEmpty.trim().toLowerCase();
      return normalized === '1' || normalized === 'true' || normalized === 'y' || normalized === 'yes';
    }
    return true;
  }

  private shouldShowResultTable(resultEmpty: RuleSetApproveViewScriptResponse['resultEmpty'], columnCount: number, rowCount: number): boolean {
    const hasExplicitResultEmpty = resultEmpty !== undefined && resultEmpty !== null && String(resultEmpty).trim() !== '';

    if (hasExplicitResultEmpty) {
      return !this.isResultEmpty(resultEmpty);
    }

    return columnCount > 0 || rowCount > 0;
  }

  private getDataSource(item: RuleTestScriptRow, sourceType: 1 | 2 | 3): RuleTestScriptDataSource | RuleTestScriptRow | null {
    if (sourceType === 1) return item.caseSumNew || null;
    if (sourceType === 2) return item.caseSumNewJoin || null;
    if (sourceType === 3) return item;
    return null;
  }
}
