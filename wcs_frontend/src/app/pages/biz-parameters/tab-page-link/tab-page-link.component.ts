import { ChangeDetectionStrategy, ChangeDetectorRef, Component, computed, DestroyRef, inject, OnDestroy, OnInit, TemplateRef, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Subscription } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { TAB_CODE_TO_TAB_KEY, TaskViewTabKey } from '@app/pages/case-manager/task-manager-query/task-manager-query.store';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { FormFieldConfig, FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';
import { PageHeaderType } from '@shared/components/page-header/page-header.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getTabPageLinkAddFormConfig } from './tab-page-link-form.config';
import { PageControl, TabPageLinkPreAdd, TabPageLinkRow, TabPageLinkService } from './tab-page-link.service';

interface SearchParam {
  type?: string;
  position?: string;
  caseTypeId?: string;
  tabPageCode?: string;
}

type TabPageLinkFormFieldConfig = FormFieldConfig & { options?: string[] };

type TabPageLinkFormConfig = FormModalConfig & {
  fields: TabPageLinkFormFieldConfig[];
};

interface TabPageOption {
  label: string;
  value: string;
}

const TASK_VIEW_TAB_TITLE_KEY_MAP: Record<TaskViewTabKey, string> = {
  caseInfo: '案件信息',
  customerInfo: '客户信息',
  loanAccount: 'caseView.tab.loanAccount',
  accountCard: '账户卡片',
  collectionHistory: '催收历史',
  ddPayment: '扣款流水',
  transactionLog: '交易流水',
  litigationInfo: '诉讼信息',
  approveTracking: '审批进度',
  feeWaiveOff: '费用减免',
  writeOffProcess: '核销后处理',
  reportOutsource: '外包信息',
  caseTag: '案件标识',
  relatedCustomers: '关联客户信息',
  repaymentPlan: '还款计划',
  paymentLog: '还款流水',
  callRecords: '通话记录'
};

@Component({
  selector: 'app-tab-page-link',
  templateUrl: './tab-page-link.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [QueryFormComponent, DataListComponent, NzButtonModule, NzIconModule, TranslatePipe]
})
export class TabPageLinkComponent implements OnInit, OnDestroy {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  pageHeaderInfo: Partial<PageHeaderType> = {
    title: '案件Tab页配置',
    breadcrumb: ['业务参数', '案件Tab页配置']
  };

  searchParam: Partial<SearchParam> = {};
  tableConfig!: AntTableConfig;
  queryFormConfig!: QueryFormConfig;
  dataList: TabPageLinkRow[] = [];
  typeList: NzSafeAny[] = [];
  caseTypeList: NzSafeAny[] = [];
  tabPageList: NzSafeAny[] = [];
  positionList: NzSafeAny[] = [];
  taskCategoryList: NzSafeAny[] = [];
  addFormConfig!: TabPageLinkFormConfig;
  tabPageLinkPreAdd?: TabPageLinkPreAdd;
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private modal = inject(NzModalService);
  private dataService = inject(TabPageLinkService);
  private formModalService = inject(FormModalService);
  private i18n = inject(I18nService);
  private destroyRef = inject(DestroyRef);
  // 当前语言
  currentLocale = computed(() => this.i18n.locale());
  private localeSub?: Subscription;

  private resolveTabTitleByCode(code?: string | null, fallbackCn?: string | null, fallbackEn?: string | null): string {
    const tabKey = code ? TAB_CODE_TO_TAB_KEY[code] : undefined;
    if (tabKey) {
      return this.i18n.translate(TASK_VIEW_TAB_TITLE_KEY_MAP[tabKey]);
    }

    return this.currentLocale() === 'en-US' ? fallbackEn || fallbackCn || '' : fallbackCn || fallbackEn || '';
  }

  private buildTabPageOptions(tabPages: TabPageLinkPreAdd['tabPageList']): TabPageOption[] {
    return (tabPages || [])
      .filter(item => !!item.TAB_PAGE_CODE)
      .map(item => ({
        label: this.resolveTabTitleByCode(item.TAB_PAGE_CODE, item.TAB_PAGE_NAME, item.TAB_PAGE_NAME_EN),
        value: item.TAB_PAGE_CODE as string
      }));
  }

  private mapRowsWithTabDisplay(items: TabPageLinkRow[]): TabPageLinkRow[] {
    return (items || []).map(item => {
      const code = item.tabPageCode || item.TAB_PAGE_CODE || null;
      const display = this.resolveTabTitleByCode(code, item.tabPageName, item.tabPageNameEn);
      return {
        ...item,
        tabPageName: display,
        tabPageNameEn: display
      };
    });
  }

  ngOnInit(): void {
    this.initTable();
    this.localeSub = this.i18n.locale$.subscribe(() => {
      this.currentLocale();
      this.initTable();
      this.initQueryForm(this.typeList, this.positionList, this.caseTypeList, this.tabPageList);
      if (this.tabPageLinkPreAdd) {
        this.loadSearchForm(this.tabPageLinkPreAdd);
      }
      this.cdr.detectChanges();
    });
  }

  private initQueryForm(typeList: any, positionList: any, caseTypeList: any, tabPageList: any): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: false,
      fields: [
        {
          field: 'type',
          label: '类型',
          type: QueryFieldType.SELECT,
          options: typeList
        },
        {
          field: 'position',
          label: '岗位',
          type: QueryFieldType.SELECT,
          options: positionList
        },
        {
          field: 'caseTypeId',
          label: '阶段',
          type: QueryFieldType.SELECT,
          options: caseTypeList
        },
        {
          field: 'tabPageCode',
          label: '案件Tab页',
          type: QueryFieldType.SELECT,
          options: tabPageList
        }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '操作', tdTemplate: this.operationTpl(), width: 80, fixed: true, fixedDir: 'left' },
        { title: '类型', field: this.currentLocale() === 'en-US' ? 'typeNameEn' : 'typeNameCn' },
        { title: '案件Tab页', field: this.currentLocale() === 'en-US' ? 'tabPageNameEn' : 'tabPageName' },
        { title: '阶段', field: this.currentLocale() === 'en-US' ? 'caseTypeNameEn' : 'caseTypeNameCn' },
        { title: '任务队列', field: this.currentLocale() === 'en-US' ? 'taskCategoryNameEn' : 'taskCategoryNameCn' },
        { title: '岗位', field: this.currentLocale() === 'en-US' ? 'positionNameEn' : 'positionName' },
        { title: '排序', field: 'pageOrder' }
      ],
      total: 0,
      showCheckbox: false,
      loading: false,
      pageSize: 10,
      pageIndex: 1
    };
  }

  private initAddForm(): void {
    this.addFormConfig = {
      title: 'tabPageLink.form.addTitle',
      width: 720,
      fields: [
        {
          field: 'type',
          label: '类型',
          type: FormFieldType.SELECT,
          required: true,
          options: ['任务类型', '案件类型', 'Task Type', 'Case Type']
        },
        {
          field: 'caseTab',
          label: '案件Tab页',
          type: FormFieldType.SELECT,
          required: true,
          options: ['诉讼信息维护', '审批进度', '还款计划', '扣款流水', '诉讼信息', 'Collection History', 'Case Information', 'Collection Tracing', 'Loan Accounts', 'Customer Info', 'Transaction Log']
        },
        {
          field: 'stage',
          label: '阶段',
          type: FormFieldType.SELECT,
          options: ['核销处理', '电话催收', 'Write_off', 'Phone_Collection']
        },
        {
          field: 'taskList',
          label: 'tabPageLink.form.taskQueue',
          type: FormFieldType.SELECT,
          options: ['CBSG Collection Manager-4', 'Main']
        },
        {
          field: 'post',
          label: '岗位',
          type: FormFieldType.SELECT,
          options: ['CBSG Collection Manager-4', 'Main']
        },
        {
          field: 'sort',
          label: 'tabPageLink.form.sort',
          type: FormFieldType.INPUT
        }
      ]
    };
  }

  handleSearch(params: Partial<Pick<SearchParam, 'type' | 'position' | 'caseTypeId' | 'tabPageCode'>>): void {
    this.searchParam = params;
    this.getDataList(false, { pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.getDataList(false);
  }

  handleParamsChange(params: Partial<Pick<SearchParam, 'type' | 'position' | 'caseTypeId' | 'tabPageCode'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  loadSearchForm(preAdd: TabPageLinkPreAdd) {
    this.typeList = [
      { label: this.currentLocale() === 'en-US' ? 'Case Type' : '案件阶段', value: 'C' },
      { label: this.currentLocale() === 'en-US' ? 'Task Type' : '任务类型', value: 'T' }
    ];
    this.caseTypeList = [];
    this.tabPageList = [];
    this.taskCategoryList = [];
    this.positionList = [];
    this.tabPageList = this.buildTabPageOptions(preAdd.tabPageList);
    preAdd.caseTypeList.forEach(item => {
      this.caseTypeList.push({ label: this.currentLocale() === 'en-US' ? item.CASE_TYPE_NAME_EN : item.CASE_TYPE_NAME_CN, value: item.CASE_TYPE_ID });
    });

    preAdd.taskCategoryList.forEach(item => {
      this.taskCategoryList.push({ label: item.task_category_name_cn, value: item.task_category_id });
    });
    preAdd.positionList.forEach(item => {
      this.positionList.push({ label: this.currentLocale() === 'en-US' ? item.position_name_en : item.position_name, value: item.position_id });
    });
    this.initQueryForm(this.typeList, this.positionList, this.caseTypeList, this.tabPageList);
  }

  getDataList(isPred: boolean, e?: NzTableQueryParams): void {
    this.tableConfig.loading = true;
    const params: PageControl<SearchParam> = {
      size: this.tableConfig.pageSize!,
      page: e?.pageIndex || this.tableConfig.pageIndex!,
      filters: this.searchParam
    };

    this.dataService
      .query(params)
      .pipe(
        finalize(() => this.tableLoading(false)),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(res => {
        const { items, total, page } = res.pager;
        this.dataList = [...this.mapRowsWithTabDisplay(items)];
        this.tableConfig.total = total!;
        this.tableConfig.pageIndex = page!;
        this.tableChangeDetection();
      });
    if (isPred) {
      this.dataService
        .preAdd()
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe(preAdd => {
          this.typeList = [
            { label: this.currentLocale() === 'en-US' ? 'Case Type' : '案件阶段', value: 'C' },
            { label: this.currentLocale() === 'en-US' ? 'Task Type' : '任务类型', value: 'T' }
          ];
          this.caseTypeList = [];
          this.tabPageList = [];
          this.taskCategoryList = [];
          this.positionList = [];
          this.tabPageList = this.buildTabPageOptions(preAdd.tabPageList);
          preAdd.caseTypeList.forEach(item => {
            this.caseTypeList.push({ label: this.currentLocale() === 'en-US' ? item.CASE_TYPE_NAME_EN : item.CASE_TYPE_NAME_CN, value: item.CASE_TYPE_ID });
          });

          preAdd.taskCategoryList.forEach(item => {
            this.taskCategoryList.push({ label: item.task_category_name_cn, value: item.task_category_id });
          });
          preAdd.positionList.forEach(item => {
            this.positionList.push({ label: this.currentLocale() === 'en-US' ? item.position_name_en : item.position_name, value: item.position_id });
          });
          this.initQueryForm(this.typeList, this.positionList, this.caseTypeList, this.tabPageList);
          this.tabPageLinkPreAdd = preAdd;
        });
    }
  }

  deleteRow(row: TabPageLinkRow): void {
    this.modal.confirm({
      nzTitle: '确认删除该配置吗？',
      nzOnOk: () => {
        this.dataList = this.dataList.filter(i => i !== row);
        this.tableChangeDetection();
        this.message.success('删除成功');
      }
    });
  }

  add(): void {
    this.dataService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        this.typeList = [
          { label: this.currentLocale() === 'en-US' ? 'Case Type' : '案件阶段', value: 'C' },
          { label: this.currentLocale() === 'en-US' ? 'Task Type' : '任务类型', value: 'T' }
        ];
        this.caseTypeList = [];
        this.tabPageList = [];
        this.taskCategoryList = [];
        this.positionList = [];
        this.tabPageList = this.buildTabPageOptions(preAdd.tabPageList);
        preAdd.caseTypeList.forEach(item => {
          this.caseTypeList.push({ label: this.currentLocale() === 'en-US' ? item.CASE_TYPE_NAME_EN : item.CASE_TYPE_NAME_CN, value: item.CASE_TYPE_ID });
        });

        preAdd.taskCategoryList.forEach(item => {
          this.taskCategoryList.push({ label: item.task_category_name_cn, value: item.task_category_id });
        });
        preAdd.positionList.forEach(item => {
          this.positionList.push({ label: this.currentLocale() === 'en-US' ? item.position_name_en : item.position_name, value: item.position_id });
        });
        const config = getTabPageLinkAddFormConfig(this.typeList, this.tabPageList, this.caseTypeList, this.taskCategoryList, this.positionList);
        this.formModalService.openAdd(config).subscribe(formValue => {
          if (!formValue) {
            return;
          }
          this.dataService
            .create(formValue)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe(() => this.getDataList(false, { pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
        });
      });
  }

  tableLoading(isLoading: boolean): void {
    this.tableConfig.loading = isLoading;
    this.tableChangeDetection();
  }

  changePageSize(e: number): void {
    this.tableConfig.pageSize = e;
  }

  tableChangeDetection(): void {
    this.dataList = [...this.dataList];
    this.cdr.detectChanges();
  }

  delete(id: string): void {
    this.modal.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除案件Tab页 {id}', { id }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.dataService
          .delete(id)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList(false, { pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }
  ngOnDestroy() {
    this.localeSub?.unsubscribe();
  }
}
