import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, TemplateRef, inject, input, signal, ViewChild, OnInit, AfterViewInit } from '@angular/core';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { ActivatedRoute } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';

import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzSpinModule } from 'ng-zorro-antd/spin';

import { DecisionTableResponse, rulesTableService } from './rule-table-view.service';

@Component({
  selector: 'app-rule-table',
  templateUrl: './rule-table-view.component.html',
  styleUrl: './rule-table-view.component.less',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, TranslatePipe, NzSpinModule, DataListComponent]
})
export class RuleTableComponent implements OnInit, AfterViewInit {
  tableName = input<string>('');
  ruleKey = input<string>('');
  ruleType = input<string>('');

  loading = signal<boolean>(false);
  private message = inject(NzMessageService);
  private route = inject(ActivatedRoute);
  private rulesTableService = inject(rulesTableService);
  private i18nService = inject(I18nService);
  private sanitizer = inject(DomSanitizer);

  // 获取模板引用，用于自定义单元格渲染
  @ViewChild('dynamicCellTpl') dynamicCellTpl!: TemplateRef<NzSafeAny>;

  decisionTableConfig = signal<AntTableConfig | null>(null);
  decTableData = signal<NzSafeAny[]>([]);
  private apiResponseData = signal<DecisionTableResponse | null>(null);

  ngOnInit(): void {
    const tableName = this.tableName();
    const ruleKey = this.ruleKey();
    const ruleType = this.ruleType();

    if (ruleKey && ruleType) {
      this.getDataList(tableName, ruleKey, ruleType);
    } else {
      this.message.error(this.i18nService.translate('缺少规则编号或规则类型'));
      this.loading.set(false);
    }
  }

  ngAfterViewInit(): void {
    if (this.apiResponseData()) {
      this.generateTableConfig(this.apiResponseData()!);
    }
  }

  getDataList(tableName: string, ruleKey: string, ruleType: string): void {
    this.loading.set(true);
    this.rulesTableService
      .getRuleTableView(tableName, ruleKey, ruleType)
      .pipe(
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: response => {
          this.apiResponseData.set(response);
          this.flattenTableData(response);
          // if (this.dynamicCellTpl) {
          this.generateTableConfig(response);
          // }
        },
        error: () => {
          this.message.error(this.i18nService.translate('获取表格失败'));
          this.decisionTableConfig.set(null);
          this.decTableData.set([]);
        }
      });
  }

  private generateTableConfig(data: DecisionTableResponse): void {
    if (!data) {
      this.decisionTableConfig.set(null);
      return;
    }

    const headers: AntTableConfig['headers'] = [];

    // 固定列: #
    headers.push({
      title: '#',
      field: 'seq',
      width: 80
    });

    // 动态条件列: Conditions
    data.condDefs.forEach((def, index) => {
      headers.push({
        title: this.i18nService.translate(def.attribute.note),
        field: `condition_${index}`,
        // tdTemplate: this.dynamicCellTpl,
        show: true
      });
    });

    // 动态结果列: Results
    data.results.forEach((def, index) => {
      headers.push({
        title: this.i18nService.translate(def.note),
        field: `result_${index}`,
        // tdTemplate: this.dynamicCellTpl,
        show: true,
        thClassList: ['result-column-highlight'], // 为表头添加高亮样式
        tdClassFn: () => ['result-column-highlight'] // 为数据单元格添加高亮样式
      });
    });

    this.decisionTableConfig.set({
      headers: headers,
      total: data.rows.length,
      showCheckbox: false,
      isNormalTable: true,
      showPagination: false,
      pageIndex: 1,
      pageSize: 10,
      loading: false
    });
  }

  /**
   * 将API返回的嵌套数据扁平化，以适配 ant-table
   * @param data 从API获取的完整数据
   */
  private flattenTableData(data: DecisionTableResponse): void {
    const flatData = data.rows.map(rowItem => {
      const flatRow: { [key: string]: NzSafeAny } = {
        seq: rowItem.row.seq
      };

      rowItem.conditionList.forEach((condition, index) => {
        flatRow[`condition_${index}`] = condition.value;
      });

      rowItem.resultList.forEach((result, index) => {
        flatRow[`result_${index}`] = result.value;
      });

      return flatRow;
    });

    this.decTableData.set(flatData);
  }

  /**
   * 公共方法：用于在模板中安全地渲染HTML内容
   */
  public sanitizeHtml(html: string): SafeHtml {
    return this.sanitizer.bypassSecurityTrustHtml(html);
  }
}
