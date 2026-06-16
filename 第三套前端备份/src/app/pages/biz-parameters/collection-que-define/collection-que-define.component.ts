import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnDestroy, OnInit, TemplateRef, computed, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';
import { Subscription } from 'rxjs';

import { I18nService } from '@app/core/services/common/i18n.service';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { FormModalService } from '@app/shared/components/form-modal/form-modal.service';
import { FormSelectOption } from '@app/shared/components/form-modal/form-modal.types';
import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { QueryFormComponent } from '@app/shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig, SelectOption } from '@app/shared/components/query-form/query-form.types';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { CollectionQueDefine, CollectionQueDefineSearchParam, CollectionQueDefineService, PageControl, TaskCaseTypeOption } from './collection-que-define.service';
import { getCollectionQueDefineAddFormConfig, getCollectionQueDefineEditFormConfig, getCollectionQueDefineViewFormConfig } from './collection-que-define-form.config';

/**
 * 任务类型配置页面，提供任务类型列表、详情、新增、编辑和删除操作。
 */
@Component({
  selector: 'app-collection-que-define',
  templateUrl: './collection-que-define.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class CollectionQueDefineComponent implements OnInit, OnDestroy {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;
  dataList: CollectionQueDefine[] = [];
  searchParam: CollectionQueDefineSearchParam = {};
  private caseTypeOptions: SelectOption[] = [];

  private readonly currentLocale = computed(() => this.i18n.locale());
  private readonly dataService = inject(CollectionQueDefineService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly message = inject(NzMessageService);
  private readonly i18n = inject(I18nService);
  private readonly formModalService = inject(FormModalService);
  private readonly modalSrv = inject(NzModalService);
  private localeSub?: Subscription;

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.loadCaseTypeOptions();
    this.localeSub = this.i18n.locale$.subscribe(() => {
      this.initQueryForm();
      this.initTable();
      this.updateCaseTypeOptions();
      this.cdr.detectChanges();
    });
  }

  /**
   * 初始化查询表单配置。
   */
  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: false,
      fields: [
        { field: 'taskCategoryId', label: '任务队列ID', type: QueryFieldType.INPUT, placeholder: '请输入', allowClear: true },
        { field: 'caseTypeId', label: '任务类型', type: QueryFieldType.SELECT, placeholder: '请选择', options: this.caseTypeOptions, allowClear: true },
        { field: 'taskCategoryNameCn', label: '任务队列名称', type: QueryFieldType.INPUT, placeholder: '请输入', allowClear: true },
        { field: 'taskCategoryNameEn', label: '任务队列名称（英）', type: QueryFieldType.INPUT, placeholder: '请输入', allowClear: true },
        {
          field: 'hangupFlag',
          label: '暂挂标识',
          type: QueryFieldType.SELECT,
          placeholder: '请选择',
          options: this.yesNoOptions(),
          allowClear: true
        },
        {
          field: 'isSysCategory',
          label: '是否系统队列',
          type: QueryFieldType.SELECT,
          placeholder: '请选择',
          options: this.yesNoOptions(),
          allowClear: true
        }
      ]
    };
  }

  /**
   * 按当前语言初始化表格列配置。
   */
  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '任务队列ID', field: 'taskCategoryId' },
        { title: '任务队列名称', field: 'taskCategoryNameCn' },
        { title: '任务队列名称（英）', field: 'taskCategoryNameEn' },
        { title: '暂挂标识', field: 'hangupFlag' },
        { title: '分配方式', field: 'assignMethod' },
        { title: '分配策略', field: 'assignStrategy' },
        { title: '是否系统队列', field: 'isSysCategory' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 180 }
      ],
      total: this.tableConfig?.total ?? 0,
      pageIndex: this.tableConfig?.pageIndex ?? 1,
      pageSize: this.tableConfig?.pageSize ?? 10,
      showCheckbox: false,
      loading: this.tableConfig?.loading ?? false
    };
  }

  /**
   * 加载任务类型列表。
   */
  getDataList(e?: NzTableQueryParams): void {
    const pageIndex = e?.pageIndex || this.tableConfig.pageIndex || 1;
    const pageSize = e?.pageSize || this.tableConfig.pageSize || 10;
    const params: PageControl = { page: pageIndex, size: pageSize, filters: this.searchParam };
    this.tableConfig = { ...this.tableConfig, loading: true, pageIndex, pageSize };

    this.dataService
      .query(params)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(res => {
        this.dataList = (res.items || []).map(item => ({ ...item, id: item.taskCategoryId }));
        this.tableConfig = { ...this.tableConfig, total: res.total, pageIndex: res.page, pageSize: res.size };
        this.cdr.detectChanges();
      });
  }

  handleParamsChange(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...(params as CollectionQueDefineSearchParam) };
    this.cdr.detectChanges();
  }

  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...(params as CollectionQueDefineSearchParam) };
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  /**
   * 切换分页大小并回到第一页。
   */
  changePageSize(size: number): void {
    this.tableConfig = { ...this.tableConfig, pageSize: size, pageIndex: 1 };
    this.getDataList({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  /**
   * 刷新当前页列表。
   */
  reloadTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  /**
   * 打开新增任务类型弹窗，并在保存成功后刷新第一页。
   */
  add(): void {
    this.dataService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        const config = getCollectionQueDefineAddFormConfig(this.toCaseTypeOptions(preAdd.caseTypeList), this.assignStrategyOptions());
        this.formModalService
          .openAdd(config)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .create(formValue as CollectionQueDefine)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  /**
   * 打开任务类型详情弹窗。
   */
  view(taskCategoryId: string): void {
    this.dataService
      .getDetail(taskCategoryId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const cfg = getCollectionQueDefineViewFormConfig();
        const caseTypeName = this.currentLocale() === 'en-US' ? detail.caseType?.caseTypeNameEn : detail.caseType?.caseTypeNameCn;
        cfg.initialData = {
          ...detail.taskCategory,
          caseTypeId: caseTypeName || detail.taskCategory.caseTypeId
        } as Record<string, NzSafeAny>;
        this.formModalService.open(cfg).pipe(takeUntilDestroyed(this.destroyRef)).subscribe();
      });
  }

  /**
   * 打开编辑任务类型弹窗，并在保存成功后刷新当前页。
   */
  edit(taskCategoryId: string): void {
    this.dataService
      .preUpdate(taskCategoryId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const config = getCollectionQueDefineEditFormConfig(this.toCaseTypeOptions(detail.caseTypeList), this.assignStrategyOptions());
        this.formModalService
          .openEdit(config, { ...detail.taskCategory } as Record<string, NzSafeAny>)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .update(formValue as CollectionQueDefine)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  /**
   * 删除任务类型，并在删除成功后刷新第一页。
   */
  delete(taskCategoryId: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除任务类型配置 {taskCategoryId}', { taskCategoryId }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.dataService
          .delete(taskCategoryId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  ngOnDestroy(): void {
    this.localeSub?.unsubscribe();
  }

  private toCaseTypeOptions(list: TaskCaseTypeOption[]): FormSelectOption[] {
    return (list || []).map(item => ({
      label: this.currentLocale() === 'en-US' ? item.caseTypeNameEn || item.caseTypeId : item.caseTypeNameCn || item.caseTypeId,
      value: item.caseTypeId
    }));
  }

  private loadCaseTypeOptions(): void {
    this.dataService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        this.caseTypeOptions = this.toCaseTypeOptions(preAdd.caseTypeList);
        this.updateCaseTypeOptions();
        this.cdr.detectChanges();
      });
  }

  private updateCaseTypeOptions(): void {
    const caseTypeField = this.queryFormConfig.fields.find(field => field.field === 'caseTypeId');
    if (caseTypeField) {
      caseTypeField.options = this.caseTypeOptions;
    }
  }

  private yesNoOptions(): SelectOption[] {
    return [
      { label: 'Y', value: 'Y' },
      { label: 'N', value: 'N' }
    ];
  }

  private assignStrategyOptions(): FormSelectOption[] {
    return [
      { label: this.currentLocale() === 'en-US' ? 'COUNTAMOUNTBALANCE' : '数量金额均衡', value: 'COUNTAMOUNTBALANCE' },
      { label: this.currentLocale() === 'en-US' ? 'ROUNDROBIN' : '轮询分配', value: 'ROUNDROBIN' }
    ];
  }
}
