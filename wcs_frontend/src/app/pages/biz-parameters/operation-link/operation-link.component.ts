import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnDestroy, OnInit, TemplateRef, computed, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Subscription } from 'rxjs';
import { finalize } from 'rxjs/operators';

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
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getOperationLinkAddFormConfig } from './operation-link-form.config';
import { OperationLinkAdd, OperationLinkPreAdd, OperationLinkRow, OperationLinkSearchParam, OperationLinkSelectOption, OperationLinkService, PageControl } from './operation-link.service';

@Component({
  selector: 'app-operation-link',
  templateUrl: './operation-link.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [QueryFormComponent, DataListComponent, NzButtonModule, NzIconModule, TranslatePipe]
})
export class OperationLinkComponent implements OnInit, OnDestroy {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  pageHeaderInfo: Partial<PageHeaderType> = {
    title: '功能按钮配置',
    breadcrumb: ['业务参数', '功能按钮配置']
  };

  searchParam: OperationLinkSearchParam = {};
  tableConfig!: AntTableConfig;
  queryFormConfig!: QueryFormConfig;
  dataList: OperationLinkRow[] = [];

  private preAddData?: OperationLinkPreAdd;
  private typeOptions: SelectOption[] = [];
  private isSmeOptions: SelectOption[] = [];
  private caseTypeOptions: SelectOption[] = [];
  private operateOptions: SelectOption[] = [];
  private positionOptions: SelectOption[] = [];
  private taskCategoryOptions: SelectOption[] = [];
  private queryInFlightKey?: string;

  private readonly currentLocale = computed(() => this.i18n.locale());
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly modal = inject(NzModalService);
  private readonly dataService = inject(OperationLinkService);
  private readonly formModalService = inject(FormModalService);
  private readonly i18n = inject(I18nService);
  private readonly destroyRef = inject(DestroyRef);
  private localeSub?: Subscription;

  ngOnInit(): void {
    this.initOptionCaches();
    this.initQueryForm();
    this.initTable();
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
    this.localeSub = this.i18n.locale$.subscribe(() => {
      this.initOptionCaches();
      if (this.preAddData) {
        this.applyPreAddOptions(this.preAddData);
      }
      this.initTable();
      this.initQueryForm();
      this.cdr.detectChanges();
    });
  }

  private initOptionCaches(): void {
    this.typeOptions = [
      { label: this.currentLocale() === 'en-US' ? 'Case Type' : '案件类型', value: 'C' },
      { label: this.currentLocale() === 'en-US' ? 'Task Type' : '任务类型', value: 'T' }
    ];
    this.isSmeOptions = [
      { label: '零售', value: '0' },
      { label: 'SME', value: '1' }
    ];
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: false,
      fields: [
        { field: 'type', label: '类型', type: QueryFieldType.SELECT, options: this.typeOptions, allowClear: true },
        { field: 'isSme', label: '零售/SME', type: QueryFieldType.SELECT, options: this.isSmeOptions, allowClear: true },
        { field: 'position', label: '岗位', type: QueryFieldType.SELECT, options: this.positionOptions, allowClear: true },
        { field: 'caseTypeId', label: '阶段', type: QueryFieldType.SELECT, options: this.caseTypeOptions, allowClear: true },
        { field: 'taskCategoryId', label: '任务队列', type: QueryFieldType.SELECT, options: this.taskCategoryOptions, allowClear: true },
        { field: 'operateCode', label: '功能按钮', type: QueryFieldType.SELECT, options: this.operateOptions, allowClear: true }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '操作', tdTemplate: this.operationTpl(), width: 80 },
        { title: '类型', field: this.currentLocale() === 'en-US' ? 'typeNameEn' : 'typeNameCn' },
        { title: '零售/SME', field: this.currentLocale() === 'en-US' ? 'isSmeNameEn' : 'isSmeNameCn' },
        { title: '功能按钮', field: this.currentLocale() === 'en-US' ? 'operateNameEn' : 'operateName' },
        { title: '阶段', field: this.currentLocale() === 'en-US' ? 'caseTypeNameEn' : 'caseTypeNameCn' },
        { title: '任务队列', field: this.currentLocale() === 'en-US' ? 'taskCategoryNameEn' : 'taskCategoryNameCn' },
        { title: '岗位', field: this.currentLocale() === 'en-US' ? 'positionNameEn' : 'positionName' },
        { title: '排序', field: 'buttonOrder' }
      ],
      total: this.tableConfig?.total ?? 0,
      showCheckbox: false,
      loading: this.tableConfig?.loading ?? false,
      pageSize: this.tableConfig?.pageSize ?? 10,
      pageIndex: this.tableConfig?.pageIndex ?? 1
    };
  }

  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...(params as OperationLinkSearchParam) };
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleParamsChange(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...(params as OperationLinkSearchParam) };
    this.cdr.detectChanges();
  }

  getDataList(e?: NzTableQueryParams): void {
    const pageIndex = e?.pageIndex || this.tableConfig.pageIndex || 1;
    const pageSize = e?.pageSize || this.tableConfig.pageSize || 10;
    const params: PageControl = {
      size: pageSize,
      page: pageIndex,
      filters: this.searchParam
    };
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
        this.applyQueryOptions(res.operateList, res.caseTypeList, res.taskCategoryList, res.positionList);
        this.dataList = [...(res.items || [])];
        this.tableConfig = { ...this.tableConfig, total: res.total, pageIndex: res.page, pageSize: res.size };
        this.cdr.detectChanges();
      });
  }

  add(): void {
    this.dataService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        this.applyPreAddOptions(preAdd);
        const config = this.getFormConfig();
        this.formModalService.openAdd(config).subscribe(formValue => {
          if (!formValue) {
            return;
          }
          this.dataService
            .create(formValue as OperationLinkAdd)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
        });
      });
  }

  delete(id: string): void {
    this.modal.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除功能按钮配置 {id}', { id }),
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

  changePageSize(size: number): void {
    this.tableConfig = { ...this.tableConfig, pageSize: size, pageIndex: 1 };
    this.getDataList({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  ngOnDestroy(): void {
    this.localeSub?.unsubscribe();
  }

  private applyPreAddOptions(preAdd: OperationLinkPreAdd): void {
    this.preAddData = preAdd;
    this.operateOptions = this.toSelectOptions(preAdd.operateList);
    this.caseTypeOptions = this.toSelectOptions(preAdd.caseTypeList);
    this.taskCategoryOptions = this.toSelectOptions(preAdd.taskCategoryList);
    this.positionOptions = this.toSelectOptions(preAdd.positionList);
    this.initQueryForm();
  }

  private applyQueryOptions(
    operateList?: OperationLinkSelectOption[],
    caseTypeList?: OperationLinkSelectOption[],
    taskCategoryList?: OperationLinkSelectOption[],
    positionList?: OperationLinkSelectOption[]
  ): void {
    if (operateList) {
      this.operateOptions = this.toSelectOptions(operateList);
    }
    if (caseTypeList) {
      this.caseTypeOptions = this.toSelectOptions(caseTypeList);
    }
    if (taskCategoryList) {
      this.taskCategoryOptions = this.toSelectOptions(taskCategoryList);
    }
    if (positionList) {
      this.positionOptions = this.toSelectOptions(positionList);
    }
    this.initQueryForm();
  }

  private getFormConfig(): ReturnType<typeof getOperationLinkAddFormConfig> {
    return getOperationLinkAddFormConfig(
      this.typeOptions as FormSelectOption[],
      this.isSmeOptions as FormSelectOption[],
      this.operateOptions as FormSelectOption[],
      this.caseTypeOptions as FormSelectOption[],
      this.taskCategoryOptions as FormSelectOption[],
      this.positionOptions as FormSelectOption[]
    );
  }

  private toSelectOptions(list: OperationLinkSelectOption[]): SelectOption[] {
    return (list || [])
      .filter(item => !!item.id)
      .map(item => ({
        label: this.currentLocale() === 'en-US' ? item.nameEn || item.nameCn || item.id : item.nameCn || item.nameEn || item.id,
        value: item.id
      }));
  }
}
