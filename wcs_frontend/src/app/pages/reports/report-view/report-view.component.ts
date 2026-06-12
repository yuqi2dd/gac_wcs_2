import { SelectionModel } from '@angular/cdk/collections';
import { FlatTreeControl } from '@angular/cdk/tree';
import { CommonModule, formatDate } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';

import { I18nService } from '@app/core/services/common/i18n.service';
import { AntTableConfig, TableHeader } from '@app/shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzTreeFlatDataSource, NzTreeFlattener, NzTreeViewModule } from 'ng-zorro-antd/tree-view';

import { ReportDataOption, ReportDataQueryRequest, ReportDataReportOption, ReportDataTreeNode, ReportViewService } from './report-view.service';

interface TreeNode {
  id: string;
  name: string;
  type: 'CATEGORY' | 'TYPE';
  children?: TreeNode[];
}

interface FlatNode {
  expandable: boolean;
  name: string;
  id: string;
  level: number;
  type: 'CATEGORY' | 'TYPE';
}

@Component({
  selector: 'app-report-view',
  templateUrl: './report-view.component.html',
  styleUrls: ['./report-view.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzGridModule, NzCardModule, NzButtonModule, NzSelectModule, NzDatePickerModule, NzIconModule, NzTreeViewModule, DataListComponent, TranslatePipe]
})
export class ReportViewComponent implements OnInit {
  treeControl = new FlatTreeControl<FlatNode>(
    node => node.level,
    node => node.expandable
  );
  treeFlattener = new NzTreeFlattener<TreeNode, FlatNode>(
    (node, level) => ({
      expandable: !!node.children && node.children.length > 0,
      name: node.name,
      id: node.id,
      level,
      type: node.type
    }),
    node => node.level,
    node => node.expandable,
    node => node.children
  );
  dataSource = new NzTreeFlatDataSource(this.treeControl, this.treeFlattener);
  hasChild = (_: number, node: FlatNode): boolean => node.expandable;
  treeSelection = new SelectionModel<FlatNode>(false);

  collectionOrgOptions: ReportDataOption[] = [];
  reportOptions: ReportDataReportOption[] = [];

  selectedReportTypeId: string | null = null;
  selectedReportNumber: string | null = null;
  selectedReportParams: string[] = [];

  beginDate: Date | null = null;
  endDate: Date | null = null;
  collectionOrg: string | null = null;

  tableConfig!: AntTableConfig;
  tableData: NzSafeAny[] = [];
  currentReportName = '';

  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private service = inject(ReportViewService);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);

  ngOnInit(): void {
    this.initTable();
    this.loadInit();
  }

  onClickTreeNode(node: FlatNode): void {
    if (node.type !== 'TYPE') {
      this.treeControl.toggle(node);
      return;
    }
    this.treeSelection.select(node);
    this.selectedReportTypeId = node.id;
    this.selectedReportNumber = null;
    this.reportOptions = [];
    this.selectedReportParams = [];
    this.resetQueryParams();
    this.loadReports(node.id);
  }

  onReportChange(reportNumber: string): void {
    this.selectedReportNumber = reportNumber;
    const selected = this.reportOptions.find(item => item.reportNumber === reportNumber);
    this.selectedReportParams = selected?.params || [];
    this.resetQueryParams();
  }

  canShowParam(param: string): boolean {
    return this.selectedReportParams.includes(param);
  }

  queryReport(): void {
    if (!this.selectedReportNumber) {
      this.message.warning(this.i18n.translate('请先选择报表'));
      return;
    }

    this.loadReportPage(1, this.tableConfig.pageSize);
  }

  onPageIndexChange(params: { pageIndex: number; pageSize: number }): void {
    if (!this.selectedReportNumber) {
      return;
    }
    this.loadReportPage(params.pageIndex, params.pageSize);
  }

  onPageSizeChange(size: number): void {
    if (!this.selectedReportNumber) {
      return;
    }
    this.loadReportPage(1, size);
  }

  exportReport(): void {
    if (!this.selectedReportNumber) {
      this.message.warning(this.i18n.translate('请先选择报表'));
      return;
    }
    const req = this.buildRequest();
    this.service.export(req).subscribe({
      next: async blob => {
        const errorMessage = await this.tryParseBlobMessage(blob);
        if (errorMessage) {
          this.message.error(errorMessage);
          return;
        }
        const fileName = `${this.currentReportName || 'report-data'}-${new Date().getTime()}.csv`;
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = fileName;
        link.click();
        window.URL.revokeObjectURL(url);
      },
      error: async err => {
        const messageFromBlob = await this.tryParseErrorMessage(err?.error);
        this.message.error(messageFromBlob || this.i18n.translate('导出失败，请稍后重试'));
      }
    });
  }

  private loadInit(): void {
    this.service
      .init()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(init => {
        this.collectionOrgOptions = init.collectionOrgList || [];
        this.dataSource.setData(this.toTree(init.tree || []));
        this.treeControl.expandAll();
        const firstType = this.treeControl.dataNodes.find(node => node.type === 'TYPE');
        if (firstType) {
          this.onClickTreeNode(firstType);
        }
        this.cdr.detectChanges();
      });
  }

  private loadReports(reportTypeId: string): void {
    this.service
      .getReportsByType(reportTypeId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(resp => {
        this.reportOptions = resp.reports || [];
        const first = this.reportOptions[0];
        if (first) {
          this.selectedReportNumber = first.reportNumber;
          this.selectedReportParams = first.params || [];
        }
        this.cdr.detectChanges();
      });
  }

  private loadReportPage(pageIndex: number, pageSize: number): void {
    this.tableConfig = { ...this.tableConfig, loading: true, pageIndex, pageSize };
    const req = this.buildRequest(pageIndex, pageSize);
    this.service
      .query(req)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: response => {
          this.currentReportName = response.reportName || '';
          this.applyTable(response.columns || [], response.rows || [], response.total || 0, response.pageIndex || pageIndex, response.pageSize || pageSize);
          if (!response.rows || response.rows.length === 0) {
            this.message.info(this.i18n.translate('没有数据'));
          }
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        },
        error: () => {
          this.clearTable(pageIndex, pageSize);
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }
      });
  }

  private buildRequest(pageIndex?: number, pageSize?: number): ReportDataQueryRequest {
    const req: ReportDataQueryRequest = {
      reportNumber: this.selectedReportNumber!
    };
    if (pageIndex !== undefined) {
      req.pageIndex = pageIndex;
    }
    if (pageSize !== undefined) {
      req.pageSize = pageSize;
    }
    if (this.canShowParam('beginDate') && this.beginDate) {
      req.beginDate = formatDate(this.beginDate, 'yyyy-MM-dd', 'en-US');
    }
    if (this.canShowParam('endDate') && this.endDate) {
      req.endDate = formatDate(this.endDate, 'yyyy-MM-dd', 'en-US');
    }
    if (this.canShowParam('collectionOrg') && this.collectionOrg) {
      req.collectionOrg = this.collectionOrg;
    }
    return req;
  }

  private resetQueryParams(): void {
    this.beginDate = null;
    this.endDate = null;
    this.collectionOrg = null;
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false,
      showPagination: true,
      needNoScroll: true
    };
  }

  private applyTable(columns: string[], rows: Array<Record<string, string>>, total: number, pageIndex: number, pageSize: number): void {
    const headers: TableHeader[] = columns.map(col => ({ title: col, field: col }));
    this.tableData = rows.map((row, index) => ({ id: index + 1, ...row }));
    this.tableConfig = {
      ...this.tableConfig,
      headers,
      total,
      pageIndex,
      pageSize
    };
  }

  private clearTable(pageIndex: number, pageSize: number): void {
    this.tableData = [];
    this.tableConfig = {
      ...this.tableConfig,
      headers: [],
      total: 0,
      pageIndex,
      pageSize
    };
  }

  private toTree(nodes: ReportDataTreeNode[]): TreeNode[] {
    return nodes.map(node => ({
      id: node.id,
      name: node.name,
      type: node.type,
      children: (node.children || []).map(child => ({
        id: child.id,
        name: child.name,
        type: child.type,
        children: child.children || []
      }))
    }));
  }

  private async tryParseErrorMessage(errorBlob: unknown): Promise<string | null> {
    if (!(errorBlob instanceof Blob)) {
      return null;
    }
    try {
      const text = await errorBlob.text();
      const json = JSON.parse(text) as { message?: string };
      return json?.message || null;
    } catch {
      return null;
    }
  }

  private async tryParseBlobMessage(blob: Blob): Promise<string | null> {
    if (blob.type && blob.type.includes('application/json')) {
      return this.tryParseErrorMessage(blob);
    }
    try {
      const snippet = await blob.slice(0, 200).text();
      if (snippet.trim().startsWith('{')) {
        const parsed = JSON.parse(snippet) as { message?: string; code?: number };
        if (parsed?.message) {
          return parsed.message;
        }
      }
    } catch {
      return null;
    }
    return null;
  }
}
