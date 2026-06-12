import { Component, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, OnInit, computed, OnDestroy, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Subscription } from 'rxjs';
import { finalize } from 'rxjs/operators';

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

import { getOperationLinkAddFormConfig } from './operation-link-form.config';
import { OperationLinkService, OperationLinkRow, PageControl, OperationLinkPreAdd } from './operation-link.service';

interface SearchParam {
  type?: string;
  position?: string;
  caseTypeId?: string;
  operateCode?: string;
}

type OperationLinkFormFieldConfig = FormFieldConfig & { options?: string[] };

type OperationLinkFormConfig = FormModalConfig & {
  fields: OperationLinkFormFieldConfig[];
};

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

  searchParam: Partial<Pick<SearchParam, 'type' | 'position' | 'caseTypeId' | 'operateCode'>> = {};
  tableConfig!: AntTableConfig;
  queryFormConfig!: QueryFormConfig;
  dataList: OperationLinkRow[] = [];
  typeList: NzSafeAny[] = [];
  caseTypeList: NzSafeAny[] = [];
  operateList: NzSafeAny[] = [];
  positionList: NzSafeAny[] = [];
  taskCategoryList: NzSafeAny[] = [];
  addFormConfig!: OperationLinkFormConfig;
  operationLinkPreAdd?: OperationLinkPreAdd;
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private modal = inject(NzModalService);
  private dataService = inject(OperationLinkService);
  private formModalService = inject(FormModalService);
  private i18n = inject(I18nService);
  private destroyRef = inject(DestroyRef);
  // 当前语言
  currentLocale = computed(() => this.i18n.locale());
  currentLocaleName = computed(() => this.i18n.getLocaleName());
  private localeSub?: Subscription;
  ngOnInit(): void {
    this.initTable();
    // this.initAddForm();
    this.localeSub = this.i18n.locale$.subscribe(() => {
      this.currentLocale();
      this.initTable();
      this.initQueryForm(this.typeList, this.positionList, this.caseTypeList, this.operateList);
      if (this.operationLinkPreAdd) {
        this.loadSearchForm(this.operationLinkPreAdd);
      }
      this.cdr.detectChanges();
    });
  }

  private initQueryForm(typeList: any, positionList: any, caseTypeList: any, operateList: any): void {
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
          field: 'operateCode',
          label: '任务队列',
          type: QueryFieldType.SELECT,
          options: operateList
        }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '操作', tdTemplate: this.operationTpl(), width: 80, fixed: true, fixedDir: 'left' },
        { title: '类型', field: this.currentLocale() === 'en-US' ? 'typeNameEn' : 'typeNameCn' },
        { title: '功能按钮', field: this.currentLocale() === 'en-US' ? 'operateNameEn' : 'operateName' },
        { title: '阶段', field: this.currentLocale() === 'en-US' ? 'caseTypeNameEn' : 'caseTypeNameCn' },
        { title: '任务队列', field: this.currentLocale() === 'en-US' ? 'taskCategoryNameEn' : 'taskCategoryNameCn' },
        { title: '岗位', field: this.currentLocale() === 'en-US' ? 'positionNameEn' : 'positionName' },
        { title: '排序', field: 'buttonOrder' }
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
      title: '新增功能按钮配置',
      width: 720,
      fields: [
        {
          field: 'type',
          label: '类型',
          type: FormFieldType.SELECT,
          required: true,
          options: ['案件类型', '任务类型', 'Case Type', 'Task Type']
        },
        {
          field: 'functionButton',
          label: '案件Tab页',
          type: FormFieldType.SELECT,
          required: true,
          options: ['信函发送处理', '提前结清试算', '并行催收申请', 'Collection Letter', 'E.T. Apply', 'Paralell Collection']
        },
        {
          field: 'stage',
          label: '阶段',
          type: FormFieldType.SELECT,
          options: ['核销处理', '电话催收', 'Write_off', 'Phone_Collection']
        },
        {
          field: 'taskList',
          label: '任务队列',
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
          label: '排序',
          type: FormFieldType.INPUT
        }
      ]
    };
  }

  handleSearch(params: Partial<Pick<SearchParam, 'type' | 'position' | 'caseTypeId' | 'operateCode'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.getDataList(false, { pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.getDataList(false);
  }

  handleParamsChange(params: Partial<Pick<SearchParam, 'type' | 'position' | 'caseTypeId' | 'operateCode'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  loadSearchForm(preAdd: OperationLinkPreAdd) {
    this.typeList = [
      { label: this.currentLocale() === 'en-US' ? 'Case Type' : '案件阶段', value: 'C' },
      { label: this.currentLocale() === 'en-US' ? 'Task Type' : '任务类型', value: 'T' }
    ];
    this.caseTypeList = [];
    this.operateList = [];
    this.taskCategoryList = [];
    this.positionList = [];
    preAdd.operateList.forEach(item => {
      this.operateList.push({ label: this.currentLocale() === 'en-US' ? item.OPERATE_NAME_EN : item.OPERATE_NAME, value: item.OPERATE_CODE });
    });
    preAdd.caseTypeList.forEach(item => {
      this.caseTypeList.push({ label: this.currentLocale() === 'en-US' ? item.CASE_TYPE_NAME_EN : item.CASE_TYPE_NAME_CN, value: item.CASE_TYPE_ID });
    });

    preAdd.taskCategoryList.forEach(item => {
      this.taskCategoryList.push({ label: this.currentLocale() === 'en-US' ? item.task_category_name_en : item.task_category_name_cn, value: item.task_category_id });
    });
    preAdd.positionList.forEach(item => {
      this.positionList.push({ label: this.currentLocale() === 'en-US' ? item.position_name_en : item.position_name, value: item.position_id });
    });
    this.initQueryForm(this.typeList, this.positionList, this.caseTypeList, this.operateList);
  }

  getDataList(isAdd: boolean, e?: NzTableQueryParams): void {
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
        this.dataList = [...items];
        this.tableConfig.total = total!;
        this.tableConfig.pageIndex = page!;
        this.tableChangeDetection();
      });
    if (isAdd) {
      this.dataService
        .preAdd()
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe(preAdd => {
          this.typeList = [
            { label: this.currentLocale() === 'en-US' ? 'Case Type' : '案件阶段', value: 'C' },
            { label: this.currentLocale() === 'en-US' ? 'Task Type' : '任务类型', value: 'T' }
          ];
          this.caseTypeList = [];
          this.operateList = [];
          this.taskCategoryList = [];
          this.positionList = [];
          preAdd.operateList.forEach(item => {
            this.operateList.push({ label: this.currentLocale() === 'en-US' ? item.OPERATE_NAME_EN : item.OPERATE_NAME, value: item.OPERATE_CODE });
          });
          preAdd.caseTypeList.forEach(item => {
            this.caseTypeList.push({ label: this.currentLocale() === 'en-US' ? item.CASE_TYPE_NAME_EN : item.CASE_TYPE_NAME_CN, value: item.CASE_TYPE_ID });
          });

          preAdd.taskCategoryList.forEach(item => {
            this.taskCategoryList.push({ label: this.currentLocale() === 'en-US' ? item.task_category_name_en : item.task_category_name_cn, value: item.task_category_id });
          });
          preAdd.positionList.forEach(item => {
            this.positionList.push({ label: this.currentLocale() === 'en-US' ? item.position_name_en : item.position_name, value: item.position_id });
          });
          this.initQueryForm(this.typeList, this.positionList, this.caseTypeList, this.operateList);
          this.operationLinkPreAdd = preAdd;
        });
    }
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
        this.operateList = [];
        this.taskCategoryList = [];
        this.positionList = [];
        preAdd.operateList.forEach(item => {
          this.operateList.push({ label: this.currentLocale() === 'en-US' ? item.OPERATE_NAME_EN : item.OPERATE_NAME, value: item.OPERATE_CODE });
        });
        preAdd.caseTypeList.forEach(item => {
          this.caseTypeList.push({ label: this.currentLocale() === 'en-US' ? item.CASE_TYPE_NAME_EN : item.CASE_TYPE_NAME_CN, value: item.CASE_TYPE_ID });
        });

        preAdd.taskCategoryList.forEach(item => {
          this.taskCategoryList.push({ label: this.currentLocale() === 'en-US' ? item.task_category_name_en : item.task_category_name_cn, value: item.task_category_id });
        });
        preAdd.positionList.forEach(item => {
          this.positionList.push({ label: this.currentLocale() === 'en-US' ? item.position_name_en : item.position_name, value: item.position_id });
        });
        const config = getOperationLinkAddFormConfig(this.typeList, this.operateList, this.caseTypeList, this.taskCategoryList, this.positionList);
        this.formModalService.openAdd(config).subscribe(formValue => {
          if (!formValue) {
            return;
          }
          this.dataService
            .create(formValue)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe(() => this.getDataList(false, { pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
        });
        // this.message.success(this.i18n.translate('新增配置成功'));
      });
  }

  deleteRow(row: OperationLinkRow): void {
    this.modal.confirm({
      nzTitle: '确认删除该配置吗？',
      nzOnOk: () => {
        this.dataList = this.dataList.filter(i => i !== row);
        this.tableChangeDetection();
        this.message.success('删除成功');
      }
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
          .subscribe(() => this.getDataList(false, { pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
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
  ngOnDestroy() {
    this.localeSub?.unsubscribe();
  }
}
