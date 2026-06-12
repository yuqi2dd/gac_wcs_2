import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnDestroy, OnInit, TemplateRef, computed, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Subscription } from 'rxjs';
import { finalize, switchMap } from 'rxjs/operators';

import { TAB_CODE_TO_TAB_KEY, TaskViewTabKey } from '@app/pages/case-manager/task-manager-query/task-manager-query.store';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { FormSelectOption } from '@shared/components/form-modal/form-modal.types';
import { PageHeaderType } from '@shared/components/page-header/page-header.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig, SelectOption } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getTabPageLinkAddFormConfig } from './tab-page-link-form.config';
import { PageControl, TabPageLinkAdd, TabPageLinkPreAdd, TabPageLinkRow, TabPageLinkSearchParam, TabPageLinkService, TabPageLinkSelectOption, TabPageOption } from './tab-page-link.service';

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

  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;
  dataList: TabPageLinkRow[] = [];
  searchParam: TabPageLinkSearchParam = {};

  private preAddData?: TabPageLinkPreAdd;
  private typeOptions: SelectOption[] = [];
  private caseTypeOptions: SelectOption[] = [];
  private tabPageOptions: SelectOption[] = [];
  private positionOptions: SelectOption[] = [];
  private taskCategoryOptions: SelectOption[] = [];
  private isSmeOptions: SelectOption[] = [];
  private queryInFlightKey?: string;

  private readonly currentLocale = computed(() => this.i18n.locale());
  private readonly dataService = inject(TabPageLinkService);
  private readonly formModalService = inject(FormModalService);
  private readonly modal = inject(NzModalService);
  private readonly message = inject(NzMessageService);
  private readonly i18n = inject(I18nService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly destroyRef = inject(DestroyRef);
  private localeSub?: Subscription;

  ngOnInit(): void {
    this.initOptionCaches();
    this.initQueryForm();
    this.initTable();
    this.localeSub = this.i18n.locale$.subscribe(() => {
      this.initOptionCaches();
      if (this.preAddData) {
        this.applyPreAddOptions(this.preAddData);
      }
      this.initQueryForm();
      this.initTable();
      this.dataList = this.mapRowsWithTabDisplay(this.dataList);
      this.cdr.detectChanges();
    });
  }

  private initOptionCaches(): void {
    this.typeOptions = [
      { label: '案件类型', value: 'C' },
      { label: '任务类型', value: 'T' }
    ];
    this.isSmeOptions = [
      { label: '零售', value: '0' },
      { label: 'SME', value: '1' }
    ];
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        { field: 'type', label: '类型', type: QueryFieldType.SELECT, options: this.typeOptions, allowClear: true },
        { field: 'isSme', label: '零售/SME', type: QueryFieldType.SELECT, options: this.isSmeOptions,  isCollapsible: true },
        { field: 'position', label: '岗位', type: QueryFieldType.SELECT, options: this.positionOptions, allowClear: true, isCollapsible: true },
        { field: 'caseTypeId', label: '阶段', type: QueryFieldType.SELECT, options: this.caseTypeOptions, allowClear: true, isCollapsible: true },
        { field: 'taskCategoryId', label: '任务队列', type: QueryFieldType.SELECT, options: this.taskCategoryOptions, allowClear: true, isCollapsible: false },
        { field: 'tabPageCode', label: '案件Tab页', type: QueryFieldType.SELECT, options: this.tabPageOptions, allowClear: true, isCollapsible: true }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '类型', field: this.currentLocale() === 'en-US' ? 'typeNameEn' : 'typeNameCn' },
        { title: '零售/SME', field: this.currentLocale() === 'en-US' ? 'isSmeNameEn' : 'isSmeNameCn' },
        { title: '案件Tab页', field: this.currentLocale() === 'en-US' ? 'tabPageNameEn' : 'tabPageName' },
        { title: '阶段', field: this.currentLocale() === 'en-US' ? 'caseTypeNameEn' : 'caseTypeNameCn' },
        { title: '任务队列', field: this.currentLocale() === 'en-US' ? 'taskCategoryNameEn' : 'taskCategoryNameCn' },
        { title: '岗位', field: this.currentLocale() === 'en-US' ? 'positionNameEn' : 'positionName' },
        { title: '排序', field: 'pageOrder' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 180 },
      ],
      total: this.tableConfig?.total ?? 0,
      showCheckbox: false,
      loading: this.tableConfig?.loading ?? false,
      pageSize: this.tableConfig?.pageSize ?? 10,
      pageIndex: this.tableConfig?.pageIndex ?? 1
    };
  }

  getDataList(e?: NzTableQueryParams): void {
    const pageIndex = e?.pageIndex || this.tableConfig.pageIndex || 1;
    const pageSize = e?.pageSize || this.tableConfig.pageSize || 10;
    const params: PageControl = { page: pageIndex, size: pageSize, filters: this.searchParam };
    const queryKey = JSON.stringify(params);
    if (this.queryInFlightKey === queryKey) {
      return;
    }
    this.queryInFlightKey = queryKey;
    this.tableConfig = { ...this.tableConfig, loading: true, pageIndex, pageSize };

    this.dataService
      .query(params)
      .pipe(
        finalize(() => {
          if (this.queryInFlightKey === queryKey) {
            this.queryInFlightKey = undefined;
          }
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(res => {
        this.applyQueryOptions(res.caseTypeList, res.tabPageList, res.taskCategoryList, res.positionList);
        this.dataList = this.mapRowsWithTabDisplay(res.items || []);
        this.tableConfig = { ...this.tableConfig, total: res.total, pageIndex: res.page, pageSize: res.size };
        this.cdr.detectChanges();
      });
  }

  handleParamsChange(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...(params as TabPageLinkSearchParam) };
    this.cdr.detectChanges();
  }

  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...(params as TabPageLinkSearchParam) };
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  changePageSize(size: number): void {
    this.tableConfig = { ...this.tableConfig, pageSize: size, pageIndex: 1 };
    this.getDataList({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  reloadTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  add(): void {
    this.dataService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        this.applyPreAddOptions(preAdd);
        const config = this.getFormConfig('新增案件Tab页配置');
        this.formModalService
          .openAdd(config)
          .pipe(
            switchMap(formValue => {
              const req = formValue as TabPageLinkAdd | undefined;
              if (!req) {
                throw new Error('FORM_CANCELLED');
              }
              return this.dataService.checkAdd(req).pipe(
                switchMap(check => {
                  if (check.ajaxString === 'A') {
                    throw new Error('已存在上级案件Tab页配置');
                  }
                  if (check.ajaxString === 'B') {
                    throw new Error('案件Tab页配置已存在');
                  }
                  return this.dataService.create(req);
                })
              );
            }),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe({
            next: () => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }),
            error: err => {
              if (err?.message && err.message !== 'FORM_CANCELLED') {
                this.message.error(this.i18n.translate(err.message));
              }
            }
          });
      });
  }

  edit(row: TabPageLinkRow): void {
    this.dataService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        this.applyPreAddOptions(preAdd);
        const config = this.getFormConfig('编辑案件Tab页配置');
        const initialData = {
          ...row,
          position: row.positionId
        } as Record<string, NzSafeAny>;

        this.formModalService
          .openEdit(config, initialData)
          .pipe(
            switchMap(formValue => {
              const req = formValue as TabPageLinkAdd | undefined;
              if (!req) {
                throw new Error('FORM_CANCELLED');
              }
              return this.dataService.update(req);
            }),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe({
            next: () => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }),
            error: err => {
              if (err?.message && err.message !== 'FORM_CANCELLED') {
                this.message.error(this.i18n.translate(err.message));
              }
            }
          });
      });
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
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  ngOnDestroy(): void {
    this.localeSub?.unsubscribe();
  }

  private applyPreAddOptions(preAdd: TabPageLinkPreAdd): void {
    this.preAddData = preAdd;
    this.caseTypeOptions = this.toSelectOptions(preAdd.caseTypeList);
    this.taskCategoryOptions = this.toSelectOptions(preAdd.taskCategoryList);
    this.positionOptions = this.toSelectOptions(preAdd.positionList);
    this.tabPageOptions = this.toTabPageOptions(preAdd.tabPageList);
    this.initQueryForm();
  }

  private applyQueryOptions(
    caseTypeList?: TabPageLinkSelectOption[],
    tabPageList?: TabPageOption[],
    taskCategoryList?: TabPageLinkSelectOption[],
    positionList?: TabPageLinkSelectOption[]
  ): void {
    if (caseTypeList) {
      this.caseTypeOptions = this.toSelectOptions(caseTypeList);
    }
    if (taskCategoryList) {
      this.taskCategoryOptions = this.toSelectOptions(taskCategoryList);
    }
    if (tabPageList) {
      this.tabPageOptions = this.toTabPageOptions(tabPageList);
    }
    if (positionList) {
      this.positionOptions = this.toSelectOptions(positionList);
    }
    this.initQueryForm();
  }

  private getFormConfig(title: string): ReturnType<typeof getTabPageLinkAddFormConfig> {
    return {
      ...getTabPageLinkAddFormConfig(
        this.typeOptions as FormSelectOption[],
        this.tabPageOptions as FormSelectOption[],
        this.caseTypeOptions as FormSelectOption[],
        this.taskCategoryOptions as FormSelectOption[],
        this.positionOptions as FormSelectOption[],
        this.isSmeOptions as FormSelectOption[]
      ),
      title
    };
  }

  private toSelectOptions(list: TabPageLinkSelectOption[]): SelectOption[] {
    return (list || [])
      .filter(item => !!item.id)
      .map(item => ({
        label: this.currentLocale() === 'en-US' ? item.nameEn || item.nameCn || item.id : item.nameCn || item.nameEn || item.id,
        value: item.id
      }));
  }

  private toTabPageOptions(list: TabPageOption[]): SelectOption[] {
    return (list || [])
      .filter(item => !!item.tabPageCode)
      .map(item => ({
        label: this.i18n.translate(item.tabPageName),
        value: item.tabPageCode
      }));
  }

  private mapRowsWithTabDisplay(items: TabPageLinkRow[]): TabPageLinkRow[] {
    return (items || []).map(item => {
      const display = this.i18n.translate(item.tabPageName);
      return {
        ...item,
        tabPageName: display,
        tabPageNameEn: display
      };
    });
  }

}
