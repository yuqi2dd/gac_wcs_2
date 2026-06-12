import { Component, OnInit, TemplateRef, ChangeDetectionStrategy, ChangeDetectorRef, inject, viewChild } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { CollectionQueryService, CaseQueryData, SearchCommonVO, MyCollectionTaskFilters } from '@app/pages/case-manager/my-collection-tasks/my-collection-tasks.service';
import { TaskManagerQueryStore } from '@app/pages/case-manager/task-manager-query/task-manager-query.store';
import { ActionCollectionApiService } from '@app/pages/common/action-drawer/action-collection-api.service';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig, SortFile } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFormConfig, QueryFieldType, SelectOption } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { UserInfoStoreService } from '@store/common-store/userInfo-store.service';

import { NzBadgeModule } from 'ng-zorro-antd/badge';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

@Component({
  selector: 'app-my-collection-tasks',
  templateUrl: './my-collection-tasks.component.html',
  styleUrls: ['./my-collection-tasks.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [QueryFormComponent, DataListComponent, NzBadgeModule, NzButtonModule, NzIconModule, TranslatePipe]
})
export class MytaskQueryComponent implements OnInit {
  searchParam: Partial<MyCollectionTaskFilters> = {
    userGroupMode: 'userMode' // 默认为 User Mode
  };
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  tableConfig!: AntTableConfig;
  queryFormConfig!: QueryFormConfig;

  // 是否显示认领按钮（仅在 Group Mode 下显示）
  showClaimButton = false;

  // 下拉选项（从接口获取）
  taskCategoryListOptions: string[] = [];

  checkedCashArray: CaseQueryData[] = [];
  dataList: CaseQueryData[] = [];

  private message = inject(NzMessageService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);
  private dataService = inject(CollectionQueryService);
  private userInfoService = inject(UserInfoStoreService);
  private actionCollectionApi = inject(ActionCollectionApiService);
  private taskManagerQueryStore = inject(TaskManagerQueryStore);
  private i18n = inject(I18nService);

  public getCurrentUserId(): string | number {
    return this.userInfoService.$userInfo()?.userId;
  }

  public getCurrentPositionId(): string {
    return this.userInfoService.$userInfo()?.positionId;
  }

  //分配任务
  claimNewTask(e?: NzTableQueryParams): void {
    this.tableLoading(true);
    const ClaimNewTaskParams: Pick<SearchCommonVO<NzSafeAny>, 'userId' | 'positionId' | 'page' | 'size'> = {
      userId: this.getCurrentUserId(),
      positionId: this.getCurrentPositionId(),
      page: e?.pageIndex || this.tableConfig.pageIndex!,
      size: e?.pageSize || this.tableConfig.pageSize!
    };
    this.dataService
      .claimNewTask(ClaimNewTaskParams)
      .pipe(
        finalize(() => {
          this.tableLoading(false);
        })
      )
      .subscribe(data => {
        this.dataList = [...data.taskList.items, ...this.dataList];
        this.taskCategoryListOptions = data.taskCategoryList.map(item => item.taskCategoryId);
        this.tableConfig.total = data.taskList.total!;
        this.tableConfig.pageIndex = data.taskList.page!;
        this.tableChangeDectction();
        if (data.status === 'success') {
          this.message.success(this.i18n.translate('任务分配成功'));
        } else {
          this.message.warning(this.i18n.translate('没有可分配任务'));
        }
      });
  }

  // 最左侧复选框选中触发
  selectedChecked(e: NzSafeAny): void {
    this.checkedCashArray = [...e];
  }

  reloadTable(): void {
    this.message.info(this.i18n.translate('已经刷新了'));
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
    const userId = this.getCurrentUserId();
    const positionId = this.getCurrentPositionId();
    const filters = this.buildFilters(this.searchParam);
    const params: SearchCommonVO<MyCollectionTaskFilters> = {
      userId: userId,
      positionId: positionId,
      size: this.tableConfig.pageSize!,
      page: e?.pageIndex || this.tableConfig.pageIndex!,
      filters
    };
    this.dataService
      .getMyCollectionTaskQueryList(params)
      .pipe(
        finalize(() => {
          this.tableLoading(false);
        })
      )
      .subscribe(data => {
        // 为每个任务添加 id 字段（复选框依赖 id 字段）
        this.dataList = data.taskList.items.map(item => ({
          ...item
        }));
        this.taskCategoryListOptions = data.taskCategoryList.map(item => item.taskCategoryId);
        this.tableConfig.total = data.taskList.total!;
        this.tableConfig.pageIndex = data.taskList.page!;

        // 更新查询表单中的任务队列选项
        this.updateTaskCategoryOptions();

        // 根据 userGroupMode 显示或隐藏认领按钮和复选框
        const isGroupMode = this.searchParam.userGroupMode === 'groupMode';
        this.showClaimButton = isGroupMode;
        this.tableConfig.showCheckbox = isGroupMode;

        // 切换模式时清空已选中的任务
        if (!isGroupMode) {
          this.checkedCashArray = [];
        }

        this.tableChangeDectction();
      });
  }

  /** 处理查询 */
  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = params;
    this.getDataList();
  }

  /** 处理重置 */
  handleReset(): void {
    this.searchParam = {
      userGroupMode: 'userMode' // 重置时保持默认值
    };
    this.getDataList();
  }

  /*处理*/
  process(accountId: string, caseId: string, taskId: string, taskCategoryId: string): void {
    this.taskManagerQueryStore.clear();
    this.tableLoading(true);

    this.actionCollectionApi
      .queryTaskManager({
        caseId: caseId,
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
          this.message.warning(this.i18n.translate('初始化任务权限失败，将尝试直接进入任务详情'));
          this.router.navigate(['/default/case-manager/task-view', accountId, caseId, taskId || ''], {
            queryParams: {
              taskCategoryId: taskCategoryId || ''
            }
          });
        }
      });
  }

  changeSort(e: SortFile): void {
    this.message.info(
      this.i18n.translate('排序字段：{field}，排序为：{sort}', {
        field: e.fileName ?? '',
        sort: e.sortDir ?? ''
      })
    );
  }

  // 修改一页几条
  changePageSize(e: number): void {
    this.tableConfig.pageSize = e;
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: false,
      fields: [
        {
          field: 'userGroupMode',
          label: '工作模式',
          type: QueryFieldType.RADIO,
          options: [
            { label: '个人模式', value: 'userMode' },
            { label: '组模式', value: 'groupMode' }
          ],
          autoSearch: true // 切换时自动触发查询
        },
        {
          field: 'bpName',
          label: '客户姓名',
          type: QueryFieldType.INPUT,
          placeholder: '请输入客户姓名'
        },
        {
          field: '银行账号',
          label: '账户ID',
          type: QueryFieldType.INPUT,
          placeholder: '请输入账户ID'
        },
        {
          field: 'taskCategorySelected',
          label: '任务队列',
          type: QueryFieldType.SELECT,
          placeholder: '请选择任务队列',
          options: this.taskCategoryListOptions,
          allowClear: true,
          isCollapsible: true
        },
        {
          field: 'createTime',
          label: '派单日期',
          type: QueryFieldType.DATE,
          placeholder: '请选择派单日期',
          isCollapsible: true
        },
        {
          field: 'actionCode',
          label: '最近行动代码',
          type: QueryFieldType.INPUT,
          placeholder: '请输入最近行动代码',
          isCollapsible: true
        },
        {
          field: 'handleStatus',
          label: '任务状态',
          type: QueryFieldType.SELECT,
          placeholder: '请选择任务状态',
          options: [
            { label: '未处理', value: 'Not Handle' },
            { label: '今日未处理', value: 'Not Handle Today' },
            { label: '今日已处理', value: 'Has Handle Today' }
          ] as SelectOption[],
          allowClear: true,
          isCollapsible: true
        },
        {
          field: 'NoFollowUpDays',
          label: '未跟进天数',
          type: QueryFieldType.NUMBER,
          placeholder: '请输入未跟进天数',
          min: 0,
          step: 1,
          isCollapsible: true
        },
        {
          field: 'firstOrderField',
          label: '一级排序字段',
          type: QueryFieldType.SELECT,
          placeholder: '请选择一级排序字段',
          options: [
            { label: '最近行动时间(升序)', value: 'task.appoint_date_asc' },
            { label: '最近行动时间(降序)', value: 'task.appoint_date_desc' },
            // { label: '行动代码(升序)', value: 'bcc.collection_code2_asc' },
            // { label: '行动代码(降序)', value: 'bcc.collection_code2_desc' },
            { label: '最后跟进时间(升序)', value: 'ccsj.last_collection_time_asc' },
            { label: '最后跟进时间(降序)', value: 'ccsj.last_collection_time_desc' },
            { label: 'PTP结果(升序)', value: 'ccsj.ptp_result_asc' },
            { label: 'PTP结果(降序)', value: 'ccsj.ptp_result_desc' }
          ],
          allowClear: true,
          isCollapsible: true
        },
        {
          field: 'secondOrderField',
          label: '二级排序字段',
          type: QueryFieldType.SELECT,
          placeholder: '请选择二级排序字段',
          options: [
            { label: '客户姓名(升序)', value: 'cc.customer_name_asc' },
            { label: '客户姓名(降序)', value: 'cc.customer_name_desc' },
            { label: '未跟进天数(升序)', value: 'task.no_followup_days_asc' },
            { label: '未跟进天数(降序)', value: 'task.no_followup_days_desc' },
            { label: '逾期标志(升序)', value: 'cc.overdue_dd_asc' },
            { label: '逾期标志(降序)', value: 'cc.overdue_dd_desc' },
            { label: '逾期总额(升序)', value: 'cc.total_od_amt_asc' },
            { label: '逾期总额(降序)', value: 'cc.total_od_amt_desc' },
            { label: '未结清本金(升序)', value: 'cc.reside_due_principal_amt_asc' },
            { label: '未结清本金(降序)', value: 'cc.reside_due_principal_amt_desc' },
            { label: '派单日期(升序)', value: 'task.create_time_asc' },
            { label: '派单日期(降序)', value: 'task.create_time_desc' }
          ],
          allowClear: true,
          isCollapsible: true
        }
      ]
    };
  }

  /** 更新任务队列选项（动态从接口获取） */
  private updateTaskCategoryOptions(): void {
    const taskCategoryField = this.queryFormConfig.fields.find(f => f.field === 'taskCategorySelected');
    if (taskCategoryField) {
      taskCategoryField.options = this.taskCategoryListOptions;
    }
  }

  private buildFilters(raw: Partial<MyCollectionTaskFilters>): MyCollectionTaskFilters {
    const filters: MyCollectionTaskFilters = {
      ...raw
    };

    if (raw.taskCategorySelected) {
      filters.taskCategoryId = raw.taskCategorySelected;
    }

    const firstSortPair = this.parseOrderValue(raw.firstOrderField);
    if (firstSortPair) {
      filters.firstOrderField = firstSortPair.field;
      filters.firstSort = firstSortPair.sort;
    }

    const secondSortPair = this.parseOrderValue(raw.secondOrderField);
    if (secondSortPair) {
      filters.secondOrderField = secondSortPair.field;
      filters.secondSort = secondSortPair.sort;
    }

    delete filters.taskCategorySelected;

    return filters;
  }

  private parseOrderValue(value?: string): { field: string; sort: string } | null {
    if (!value) {
      return null;
    }

    const splitIndex = value.lastIndexOf('_');
    if (splitIndex <= 0 || splitIndex >= value.length - 1) {
      return null;
    }

    const field = value.slice(0, splitIndex);
    const sort = value.slice(splitIndex + 1);
    if (!field || (sort !== 'asc' && sort !== 'desc')) {
      return null;
    }

    return { field, sort };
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
          title: '客户',
          field: 'customer_name'
        },
        {
          title: '任务队列名称',
          field: 'taskType'
        },
        {
          title: '逾期天数',
          field: 'totalODDays'
        },
        {
          title: '任务状态',
          field: 'statusID'
        },
        {
          title: '未跟进天数',
          field: 'NoFollowUpDays'
        },
        {
          title: '下次联系时间',
          field: 'appointTime'
        },
        {
          title: 'PTP',
          field: 'KPTPFlag'
        },
        {
          title: '最后跟进时间',
          field: 'lstActionTime'
        },
        {
          title: '派单时间',
          field: 'createTime'
        },
        {
          title: '任务截止日',
          field: 'caseDeadEndDate'
        }
      ],
      total: 0,
      showCheckbox: false, // 默认不显示复选框，根据 userGroupMode 动态控制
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
