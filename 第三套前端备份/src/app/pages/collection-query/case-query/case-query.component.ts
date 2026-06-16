import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, signal, viewChild } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@app/core/services/common/i18n.service';
import { CaseQueryData, CollectionQueryService, OperationHistoryRsp, PageControl } from '@app/pages/collection-query/case-query/collection-query.service';
import { AntTableConfig, SortFile } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { PageHeaderType } from '@shared/components/page-header/page-header.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFormConfig, QueryFieldType } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzBadgeModule } from 'ng-zorro-antd/badge';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';
//accountId, customerName,ptpResult, rentalTerms, overdueDD, paymentDD, financialProductNme
interface SearchParam {
  accountId?: string;
  customerGroupCondition?: string;
  customerName?: string;
  ptpResult?: string;
  rentalTerms?: number;
  overdueDD?: number;
  overdueDD1?: number;
  currentCollector?: string;
  paymentDD?: Date;
  financialProductNme?: string;
  orderBy?: string;
  // F6: PTP 日期搜索
  ptpDateFrom?: string;
  ptpDateTo?: string;
  // F8: 最后操作日期搜索
  lastActionDateFrom?: string;
  lastActionDateTo?: string;
  // F7: 排序
  sortField?: string;
  sortDirection?: string;
}

/** F7: 20 个排序字段选项 */
const SORT_FIELD_OPTIONS = [
  { label: '评分', value: 'score' },
  { label: '案件类型', value: 'caseType' },
  { label: '风险评分', value: 'riskScore' },
  { label: '开始时间', value: 'startDate' },
  { label: '提醒日期', value: 'reminderDate' },
  { label: '催收金额', value: 'collectionAmount' },
  { label: '逾期天数', value: 'overdueDays' },
  { label: '客户层级', value: 'customerLevel' },
  { label: '承诺付款日期', value: 'ptpDate' },
  { label: '联系状态', value: 'contactStatus' },
  { label: '坐席分配', value: 'agentAssignment' },
  { label: '地理位置', value: 'geolocation' },
  { label: '账户状态', value: 'accountStatus' },
  { label: '付款历史评分', value: 'paymentHistoryScore' },
  { label: '通信渠道偏好', value: 'channelPreference' },
  { label: '法律状态', value: 'legalStatus' },
  { label: '重组状态', value: 'restructureStatus' },
  { label: '客户年龄段', value: 'customerAgeGroup' },
  { label: '最后联系日期', value: 'lastContactDate' },
  { label: '语言偏好', value: 'languagePreference' }
];

@Component({
  selector: 'app-case-query',
  templateUrl: './case-query.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [QueryFormComponent, DataListComponent, NzButtonModule, NzIconModule, NzBadgeModule, TranslatePipe]
})
export class CaseQueryComponent implements OnInit {
  searchParam: Partial<SearchParam> = {};
  readonly riskLevelTpl = viewChild.required<TemplateRef<NzSafeAny>>('riskLevelTpl');
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  tableConfig!: AntTableConfig;
  queryFormConfig!: QueryFormConfig;

  /** F8: 最后操作日期搜索结果（独立于案件列表） */
  lastActionResults = signal<OperationHistoryRsp[]>([]);
  /** 当前搜索模式 */
  searchMode = signal<'default' | 'ptp' | 'sort' | 'lastAction'>('default');

  pageHeaderInfo: Partial<PageHeaderType> = {
    title: '案件查询',
    breadcrumb: ['催收查询', '案件查询']
  };

  checkedCashArray: CaseQueryData[] = [];
  dataList: CaseQueryData[] = [];
  private modalSrv = inject(NzModalService);
  private message = inject(NzMessageService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);
  private dataService = inject(CollectionQueryService);
  private destroyReff = inject(DestroyRef);
  private i18n = inject(I18nService);
  // 最左侧复选框选中触发
  selectedChecked(e: NzSafeAny): void {
    this.checkedCashArray = [...e];
  }

  reloadTable(): void {
    this.message.info('已经刷新了');
    this.getDataList();
  }

  // 触发表格变更检测
  tableChangeDectction(): void {
    // 改变引用触发变更检测。
    this.dataList = [...this.dataList];
    this.cdr.detectChanges();
  }

  tableLoading(isLoading: boolean): void {
    this.tableConfig.loading = isLoading;
    this.tableChangeDectction();
  }

  getDataList(e?: NzTableQueryParams): void {
    this.tableConfig.loading = true;
    const params: PageControl<SearchParam> = {
      size: this.tableConfig.pageSize!,
      page: e?.pageIndex || this.tableConfig.pageIndex!,
      filters: this.searchParam
    };
    this.dataService
      .getCaseQueryList(params)
      .pipe(
        finalize(() => {
          this.tableLoading(false);
        })
      )
      .subscribe(data => {
        const { items, total, page } = data;
        // this.dataList = [...items];
        this.dataList = [];
        items.forEach(item => {
          this.dataList.push({ ...item, id: item.accountId });
        });
        this.tableConfig.total = total!;
        this.tableConfig.pageIndex = page!;
        this.tableChangeDectction();
      });
  }

  /** 处理查询 — 根据填写字段自动判断调用哪个 API */
  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = params;
    this.lastActionResults.set([]);

    // F8: 最后操作日期搜索优先
    if (params['lastActionDateFrom'] && params['lastActionDateTo']) {
      this.searchMode.set('lastAction');
      this.tableConfig.loading = true;
      this.dataService
        .searchByLastAction(params['lastActionDateFrom'], params['lastActionDateTo'])
        .pipe(finalize(() => this.tableLoading(false)))
        .subscribe(data => {
          this.lastActionResults.set(data || []);
          this.dataList = [];
          this.tableConfig.total = 0;
          this.tableChangeDectction();
        });
      return;
    }

    // F6: PTP 日期搜索
    if (params['ptpDateFrom'] && params['ptpDateTo']) {
      this.searchMode.set('ptp');
      this.tableConfig.loading = true;
      this.dataService
        .searchByPtpDate({
          ptpDateFrom: params['ptpDateFrom'],
          ptpDateTo: params['ptpDateTo'],
          page: this.tableConfig.pageIndex!,
          size: this.tableConfig.pageSize!
        })
        .pipe(finalize(() => this.tableLoading(false)))
        .subscribe(data => {
          const { items, total, page } = data;
          this.dataList = [...items];
          this.tableConfig.total = total!;
          this.tableConfig.pageIndex = page!;
          this.tableChangeDectction();
        });
      return;
    }

    // F7: 排序搜索
    if (params['sortField']) {
      this.searchMode.set('sort');
      this.tableConfig.loading = true;
      this.dataService
        .searchCases({
          sortField: params['sortField'],
          sortDirection: params['sortDirection'] || 'ASC',
          page: this.tableConfig.pageIndex!,
          size: this.tableConfig.pageSize!
        })
        .pipe(finalize(() => this.tableLoading(false)))
        .subscribe(data => {
          const { items, total, page } = data;
          this.dataList = [...items];
          this.tableConfig.total = total!;
          this.tableConfig.pageIndex = page!;
          this.tableChangeDectction();
        });
      return;
    }

    // 默认搜索
    this.searchMode.set('default');
    this.getDataList();
  }

  handleParamsChange(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  /** 处理重置 */
  handleReset(): void {
    this.searchParam = {};
    this.getDataList();
  }

  /*查看*/
  view(accountId: string, caseId: string): void {
    // 跳转到案件详情页面
    this.router.navigate(['/default/collection-query/case-view', accountId, caseId]);
  }

  // 导出案件
  exportCases(e?: NzTableQueryParams): void {
    if (this.dataList.length === 0) {
      this.message.warning('没有要导出的案件');
      return;
    }
    // this.message.success(`导出${this.checkedCashArray.length}条案件数据`);
    // 实际应用中调用导出接口
    // this.dataService.exportCases(this.checkedCashArray.map(item => item.id)).subscribe();
    const params: PageControl<SearchParam> = {
      size: this.tableConfig.pageSize!,
      page: e?.pageIndex || this.tableConfig.pageIndex!,
      filters: this.searchParam
    };
    this.dataService.exportCases(params).subscribe({
      next: async blob => {
        const errorMessage = await this.tryParseBlobMessage(blob);
        if (errorMessage) {
          this.message.error(errorMessage);
          return;
        }
        const currentReportName = this.i18n.translate('全量案件查询');
        const fileName = `${currentReportName || 'report-data'}-${new Date().getTime()}.csv`;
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

  changeSort(e: SortFile): void {
    this.tableConfig.loading = true;
    this.dataService
      .searchCases({
        sortField: e.fileName || '',
        sortDirection: e.sortDir === 'asc' ? 'ASC' : 'DESC',
        page: this.tableConfig.pageIndex!,
        size: this.tableConfig.pageSize!
      })
      .pipe(finalize(() => this.tableLoading(false)))
      .subscribe(data => {
        const { items, total, page } = data;
        this.dataList = [...items];
        this.tableConfig.total = total!;
        this.tableConfig.pageIndex = page!;
        this.tableChangeDectction();
      });
  }

  // 修改一页几条
  changePageSize(e: number): void {
    this.tableConfig.pageSize = e;
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        {
          field: 'customerName',
          label: '客户名称',
          type: QueryFieldType.INPUT,
          placeholder: '请输入客户名称'
        },
        {
          field: '银行账号',
          label: '账户号',
          type: QueryFieldType.INPUT,
          placeholder: '请输入账户号'
        },
        // {
        //   field: 'customerGroupCondition',
        //   label: '客户组状态',
        //   type: QueryFieldType.SELECT,
        //   placeholder: '请选择客户组状态',
        //   options: ['Active', 'Inactive', 'Suspended']
        // },
        {
          field: 'ptpResult',
          label: 'PTP Result',
          type: QueryFieldType.SELECT,
          placeholder: '请选择承诺还款结果',
          options: ['Y', 'N'],
          isCollapsible: true
        },
        {
          field: 'rentalTerms',
          label: 'Rental Terms',
          type: QueryFieldType.NUMBER,
          placeholder: '请输入租赁期限(月)',
          min: 0,
          step: 1,
          isCollapsible: true
        },
        {
          field: 'overdueDD',
          label: '逾期天数',
          type: QueryFieldType.NUMBER,
          placeholder: '请输入逾期天数',
          min: 0,
          step: 1,
          isCollapsible: true
        },
        // {
        //   field: 'overdueDaysFrom',
        //   label: 'Overdue Days (From)',
        //   type: QueryFieldType.NUMBER,
        //   placeholder: '最小逾期天数',
        //   min: 0,
        //   step: 1,
        //   isCollapsible: true
        // },
        // {
        //   field: 'overdueDaysTo',
        //   label: 'Overdue Days (To)',
        //   type: QueryFieldType.NUMBER,
        //   placeholder: '最大逾期天数',
        //   min: 0,
        //   step: 1,
        //   isCollapsible: true
        // },
        {
          field: 'currentCollector',
          label: 'Current Collector',
          type: QueryFieldType.SELECT,
          placeholder: '请选择当前催收员',
          options: ['Alice Wang', 'Bob Chen', 'Charlie Li'],
          isCollapsible: true
        },
        {
          field: 'paymentDD',
          label: 'Payment Date',
          type: QueryFieldType.DATE,
          placeholder: '请选择付款日期',
          isCollapsible: true
        },
        {
          field: 'financialProductNme',
          label: 'Financial Product',
          type: QueryFieldType.SELECT,
          placeholder: '请选择金融产品',
          options: ['Personal Loan', 'Auto Loan', 'Business Loan', 'Credit Card', 'Mortgage'],
          isCollapsible: true
        },
        // F6: PTP 日期搜索
        {
          field: 'ptpDateFrom',
          label: 'PTP 日期起始',
          type: QueryFieldType.DATE,
          placeholder: '请选择起始日期',
          isCollapsible: true
        },
        {
          field: 'ptpDateTo',
          label: 'PTP 日期结束',
          type: QueryFieldType.DATE,
          placeholder: '请选择结束日期',
          isCollapsible: true
        },
        // F8: 最后操作日期搜索
        {
          field: 'lastActionDateFrom',
          label: '最后操作日期起始',
          type: QueryFieldType.DATE,
          placeholder: '请选择起始日期',
          isCollapsible: true
        },
        {
          field: 'lastActionDateTo',
          label: '最后操作日期结束',
          type: QueryFieldType.DATE,
          placeholder: '请选择结束日期',
          isCollapsible: true
        },
        // F7: 排序字段
        {
          field: 'sortField',
          label: '排序字段',
          type: QueryFieldType.SELECT,
          placeholder: '请选择排序字段',
          options: SORT_FIELD_OPTIONS,
          isCollapsible: true
        },
        {
          field: 'sortDirection',
          label: '排序方向',
          type: QueryFieldType.SELECT,
          placeholder: '请选择排序方向',
          options: [
            { label: '升序', value: 'ASC' },
            { label: '降序', value: 'DESC' }
          ],
          isCollapsible: true
        }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        {
          title: '操作',
          tdTemplate: this.operationTpl(),
          width: 80,
          fixed: true,
          fixedDir: 'left'
        },
        {
          title: '客户名称',
          field: 'customerName',
          showSort: true
        },
        {
          title: '账户号',
          field: '银行账号',
          showSort: true
        },
        {
          title: '案件ID',
          field: 'caseId',
          showSort: true
        },
        {
          title: '逾期天数',
          field: 'overdueDD',
          showSort: true
        },
        {
          title: '逾期总金额',
          field: 'totalOdAmt',
          showSort: true
        },
        {
          title: '规则客户群标识',
          field: 'clientGroupCode'
        },
        {
          title: '风险评分',
          field: 'riskScore',
          showSort: true
        },
        {
          title: '风险级别',
          field: 'riskLevel',
          tdTemplate: this.riskLevelTpl()
        },
        {
          title: '逾期阶段',
          field: 'caseDuePhase'
        }
      ],
      total: 0,
      showCheckbox: false,
      loading: false,
      pageSize: 10,
      pageIndex: 1
    };
  }

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
  }
}
