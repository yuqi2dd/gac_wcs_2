import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@app/core/services/common/i18n.service';
import { TaskManagerQueryStore } from '@app/pages/case-manager/task-manager-query/task-manager-query.store';
import { TaskQueryFilters, TaskQueryRequest, TaskQueryRow, TaskQueryService } from '@app/pages/collection-query/task-query/task-query.service';
import { ActionCollectionApiService } from '@app/pages/common/action-drawer/action-collection-api.service';
import { AntTableConfig, SortFile } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { UserInfoStoreService } from '@store/common-store/userInfo-store.service';
import { formatDate } from '@utils/date';

import { NzBadgeModule } from 'ng-zorro-antd/badge';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

@Component({
  selector: 'app-task-query',
  templateUrl: './task-query.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [QueryFormComponent, DataListComponent, NzButtonModule, NzBadgeModule, NzIconModule, TranslatePipe]
})
export class TaskQueryComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly ptpTpl = viewChild.required<TemplateRef<NzSafeAny>>('ptpTpl');

  searchParam: Partial<TaskQueryFilters> = {};

  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;

  checkedCashArray: TaskQueryRow[] = [];
  dataList: TaskQueryRow[] = [];
  taskCategoryListOptions: string[] = [];

  private readonly router = inject(Router);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly message = inject(NzMessageService);
  private readonly i18n = inject(I18nService);
  private readonly dataService = inject(TaskQueryService);
  private readonly userInfoService = inject(UserInfoStoreService);
  private readonly actionCollectionApi = inject(ActionCollectionApiService);
  private readonly taskManagerQueryStore = inject(TaskManagerQueryStore);

  readonly viewLabel = this.i18n.translate('查看');
  readonly exportLabel = this.i18n.translate('导出');

  getCurrentUserId(): string | number {
    return this.userInfoService.$userInfo()?.userId;
  }

  getCurrentPositionId(): string {
    return this.userInfoService.$userInfo()?.positionId;
  }

  selectedChecked(e: NzSafeAny): void {
    this.checkedCashArray = [...e];
  }

  reloadTable(): void {
    this.getDataList();
  }

  tableChangeDectction(): void {
    this.dataList = [...this.dataList];
    this.cdr.detectChanges();
  }

  tableLoading(isLoading: boolean): void {
    this.tableConfig.loading = isLoading;
    this.tableChangeDectction();
  }

  getDataList(e?: NzTableQueryParams): void {
    this.tableConfig.loading = true;

    // Feature 14: 构建 filters 副本，将 ptpDateRange 拆分为 ptpDateFrom / ptpDateTo
    const filters: Record<string, NzSafeAny> = { ...this.searchParam };
    if (Array.isArray(filters['ptpDateRange']) && filters['ptpDateRange'].length === 2 && filters['ptpDateRange'][0] && filters['ptpDateRange'][1]) {
      filters['ptpDateFrom'] = formatDate(filters['ptpDateRange'][0]);
      filters['ptpDateTo'] = formatDate(filters['ptpDateRange'][1]);
    }
    delete filters['ptpDateRange'];

    const req: TaskQueryRequest<TaskQueryFilters> = {
      userId: this.getCurrentUserId(),
      positionId: this.getCurrentPositionId(),
      size: this.tableConfig.pageSize!,
      page: e?.pageIndex || this.tableConfig.pageIndex!,
      filters
    };

    this.dataService
      .query(req)
      .pipe(finalize(() => this.tableLoading(false)))
      .subscribe(data => {
        this.dataList = (data.taskList.items || []).map(item => ({
          ...item,
          id: item.taskId || undefined
        }));
        this.taskCategoryListOptions = (data.taskCategoryList || []).map(item => item.taskCategoryId);
        this.tableConfig.total = data.taskList.total || 0;
        this.tableConfig.pageIndex = data.taskList.page || 1;
        this.updateTaskCategoryOptions();
        this.tableChangeDectction();
      });
  }

  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = params;
    this.tableConfig.pageIndex = 1;
    this.getDataList();
  }

  handleReset(): void {
    this.searchParam = {};
    this.tableConfig.pageIndex = 1;
    this.getDataList();
  }

  view(accountId: string, caseId: string): void {
    if (!accountId || !caseId) {
      this.message.warning(this.i18n.translate('无效案件，无法查看详情'));
      return;
    }
    this.router.navigate(['/default/collection-query/case-view', accountId, caseId], {
      queryParams: { from: 'task-query' }
    });
  }

  process(accountId: string, caseId: string, taskId: string, taskCategoryId: string): void {
    if (!accountId || !caseId) {
      this.message.warning(this.i18n.translate('无效案件，无法查看详情'));
      return;
    }

    this.taskManagerQueryStore.clear();
    this.tableLoading(true);

    this.actionCollectionApi
      .queryTaskManager({
        caseId,
        taskId: taskId || '',
        taskCategoryId: taskCategoryId || '',
        rownum: '1',
        portfolioType: null,
        taskQueue: null,
        queryType: 'taskManagerQuery'
      })
      .pipe(finalize(() => this.tableLoading(false)))
      .subscribe({
        next: resp => {
          this.taskManagerQueryStore.set(resp);
          this.router.navigate(['/default/case-manager/task-view', accountId, caseId, taskId || ''], {
            queryParams: {
              taskCategoryId: taskCategoryId || ''
            }
          });
        },
        error: () => {
          this.message.warning('初始化任务权限失败，将尝试直接进入任务详情');
          this.router.navigate(['/default/case-manager/task-view', accountId, caseId, taskId || ''], {
            queryParams: {
              taskCategoryId: taskCategoryId || ''
            }
          });
        }
      });
  }

  exportTasks(): void {
    const req: TaskQueryRequest<TaskQueryFilters> = {
      userId: this.getCurrentUserId(),
      positionId: this.getCurrentPositionId(),
      size: this.tableConfig.pageSize!,
      page: this.tableConfig.pageIndex!,
      filters: this.searchParam
    };

    this.dataService.export(req).subscribe({
      next: blob => {
        const fileName = `tele-task-query-${new Date().getTime()}.csv`;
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
    this.message.info(`排序字段：${e.fileName},排序为:${e.sortDir}`);
  }

  changePageSize(e: number): void {
    this.tableConfig.pageSize = e;
    this.tableConfig.pageIndex = 1;
    this.getDataList();
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: false,
      fields: [
        {
          field: 'customName',
          label: '客户名称',
          type: QueryFieldType.INPUT,
          placeholder: '请输入'
        },
        {
          field: '银行账号',
          label: '账户号',
          type: QueryFieldType.INPUT,
          placeholder: '请输入'
        },
        {
          field: 'taskCategoryId',
          label: '任务队列',
          type: QueryFieldType.SELECT,
          placeholder: '请选择',
          options: this.taskCategoryListOptions,
          allowClear: true,
          isCollapsible: true
        },
        {
          field: 'ptpResult',
          label: 'PTP结果',
          type: QueryFieldType.INPUT,
          placeholder: '请输入',
          isCollapsible: true
        },
        {
          field: 'taskStatus',
          label: '任务状态',
          type: QueryFieldType.INPUT,
          placeholder: '请输入',
          isCollapsible: true
        },
        {
          field: 'overdueDD',
          label: '逾期天数(起)',
          type: QueryFieldType.NUMBER,
          placeholder: '请输入',
          min: 0,
          step: 1,
          isCollapsible: true
        },
        {
          field: 'overdueDD1',
          label: '逾期天数(止)',
          type: QueryFieldType.NUMBER,
          placeholder: '请输入',
          min: 0,
          step: 1,
          isCollapsible: true
        },
        {
          field: 'Collector',
          label: '催收员',
          type: QueryFieldType.INPUT,
          placeholder: '请输入',
          isCollapsible: true
        },
        {
          field: 'paymentDD',
          label: '还款日',
          type: QueryFieldType.INPUT,
          placeholder: '请输入',
          isCollapsible: true
        },
        {
          field: 'financialProductNme',
          label: '金融产品',
          type: QueryFieldType.INPUT,
          placeholder: '请输入',
          isCollapsible: true
        },
        {
          field: 'ptpDateRange',
          label: 'PTP日期范围',
          type: QueryFieldType.DATE_RANGE,
          isCollapsible: true
        }
      ]
    };
  }

  private updateTaskCategoryOptions(): void {
    const field = this.queryFormConfig.fields.find(item => item.field === 'taskCategoryId');
    if (field) {
      field.options = this.taskCategoryListOptions;
    }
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
        { title: '任务ID', field: 'taskId' },
        { title: '客户', field: 'customerName' },
        { title: '账户号', field: '银行账号' },
        { title: '派单时间', field: 'createTime' },
        { title: '逾期天数', field: 'overdueDD' },
        { title: '预约日期', field: 'appointDate' },
        { title: 'PTP结果', field: 'ptpResult', tdTemplate: this.ptpTpl() },
        { title: '最近行动代码', field: 'lastCollectionCode' },
        { title: '最后更新时间', field: 'lastUpdateTime' },
        { title: '任务状态', field: 'status' },
        { title: '处理人', field: 'handler' }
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
    this.getDataList();
  }
}
