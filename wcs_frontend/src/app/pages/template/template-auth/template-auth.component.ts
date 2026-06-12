import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormGroup, FormsModule } from '@angular/forms';
import { BehaviorSubject } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { getTemplateAuthAddFormConfig, getTemplateAuthEditFormConfig, getTemplateAuthViewFormConfig } from '@app/pages/template/template-auth/template-auth-form.config';
import { TemplateAuthItem, TemplateAuthOption, TemplateAuthService } from '@app/pages/template/template-auth/template-auth.service';
import { I18nService } from '@core/services/common/i18n.service';
import { SearchCommonVO } from '@core/services/types';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

@Component({
  selector: 'app-template-auth',
  templateUrl: './template-auth.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class TemplateAuthComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  tableConfig!: AntTableConfig;
  queryFormConfig!: QueryFormConfig;
  dataList: TemplateAuthItem[] = [];
  searchParam: Partial<Pick<TemplateAuthItem, 'taskCategoryName' | 'templateName' | 'contentTypeId'>> = {};

  taskCategoryOptions: TemplateAuthOption[] = [];
  contentTypeOptions: TemplateAuthOption[] = [];

  private allContentTemplateOptions: TemplateAuthOption[] = [];
  private allFormatTemplateOptions: TemplateAuthOption[] = [];
  private contentTypeMap = new Map<string, TemplateAuthOption>();

  private contentTemplateOptions$ = new BehaviorSubject<TemplateAuthOption[]>([]);
  private formatTemplateOptions$ = new BehaviorSubject<TemplateAuthOption[]>([]);

  private service = inject(TemplateAuthService);
  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);
  private formModalService = inject(FormModalService);
  private modalSrv = inject(NzModalService);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.loadOptions();
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '任务队列名称', field: 'taskCategoryNameI18N' },
        { title: '模板用途', field: 'templateUseNameI18N' },
        { title: '模板类型', field: 'contentTypeNameI18N' },
        { title: '模板名称', field: 'templateNameI18N' },
        { title: '操作', tdTemplate: this.operationTpl() }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        { field: 'taskCategoryName', label: '任务队列名称', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'templateName', label: '模板名称', type: QueryFieldType.INPUT, placeholder: '请输入' },
        {
          field: 'contentTypeId',
          label: '模板类型',
          type: QueryFieldType.SELECT,
          placeholder: '请选择',
          options: this.contentTypeOptions,
          allowClear: true,
          isCollapsible: true
        }
      ]
    };
  }

  private updateQueryFormOptions(): void {
    if (!this.queryFormConfig?.fields?.length) {
      return;
    }

    this.queryFormConfig = {
      ...this.queryFormConfig,
      fields: this.queryFormConfig.fields.map(field =>
        field.field === 'contentTypeId' ? { ...field, options: this.contentTypeOptions } : field
      )
    };
  }

  public getDataList(query?: NzTableQueryParams): void {
    this.tableConfig = { ...this.tableConfig, loading: true };
    const req: SearchCommonVO<NzSafeAny> = {
      pageSize: this.tableConfig.pageSize,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      filters: this.searchParam
    };

    this.service
      .query(req)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(page => {
        this.dataList = page.list || [];
        this.tableConfig = { ...this.tableConfig, total: page.total, pageIndex: page.pageIndex };
        this.cdr.detectChanges();
      });
  }

  changePageSize(size: number): void {
    this.tableConfig = { ...this.tableConfig, pageSize: size, pageIndex: 1 };
    this.getDataList({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  reloadTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleParamsChange(params: Partial<Pick<TemplateAuthItem, 'taskCategoryName' | 'templateName' | 'contentTypeId'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: Partial<Pick<TemplateAuthItem, 'taskCategoryName' | 'templateName' | 'contentTypeId'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  add(): void {
    const initialContentTypeId = this.contentTypeOptions[0]?.value ?? '';
    this.updateTemplateOptions(initialContentTypeId);
    const isDocument = this.isDocumentType(initialContentTypeId);
    const config = getTemplateAuthAddFormConfig(
      this.taskCategoryOptions,
      this.contentTypeOptions,
      this.contentTemplateOptions$,
      this.formatTemplateOptions$,
      this.handleContentTypeChange,
      isDocument,
      !isDocument
    );
    this.formModalService
      .openAdd(config)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(formValue => {
        if (!formValue) {
          return;
        }
        this.service
          .create(formValue)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      });
  }

  view(id: string): void {
    this.service
      .detail(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const config = getTemplateAuthViewFormConfig();
        config.initialData = { ...detail } as Record<string, NzSafeAny>;
        this.formModalService.open(config).subscribe();
      });
  }

  edit(id: string): void {
    this.service
      .detail(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        this.updateTemplateOptions(detail.contentTypeId);
        const isDocument = this.isDocumentType(detail.contentTypeId);
        const config = getTemplateAuthEditFormConfig(
          this.taskCategoryOptions,
          this.contentTypeOptions,
          this.contentTemplateOptions$,
          this.formatTemplateOptions$,
          this.handleContentTypeChange,
          isDocument,
          !isDocument
        );
        const initialData: Record<string, NzSafeAny> = { ...detail };
        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.service
              .update(id, formValue)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(id: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除模板权限？'),
      nzContent: this.i18n.translate('模板权限ID：{id}', { id }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.service
          .delete(id)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  private loadOptions(): void {
    this.service
      .options()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.taskCategoryOptions = res.taskCategories || [];
        this.contentTypeOptions = res.contentTypes || [];
        this.allContentTemplateOptions = res.contentTemplates || [];
        this.allFormatTemplateOptions = res.formatTemplates || [];
        this.contentTypeMap = new Map((res.contentTypes || []).map(item => [item.value, item]));
        const defaultContentTypeId = this.contentTypeOptions[0]?.value ?? '';
        this.updateQueryFormOptions();
        this.updateTemplateOptions(defaultContentTypeId);
        this.cdr.detectChanges();
      });
  }

  private handleContentTypeChange = (value: NzSafeAny, form?: FormGroup): void => {
    const contentTypeId = String(value ?? '').trim();
    this.updateTemplateOptions(contentTypeId);
    const isDocument = this.isDocumentType(contentTypeId);
    if (form) {
      const contentTemplateCtrl = form.get('contentTemplateId');
      const formatCtrl = form.get('formatId');

      if (isDocument) {
        contentTemplateCtrl?.reset('');
        contentTemplateCtrl?.disable();
        formatCtrl?.enable();
      } else {
        formatCtrl?.reset('');
        formatCtrl?.disable();
        contentTemplateCtrl?.enable();
      }
    }
  };

  private updateTemplateOptions(contentTypeId: string): void {
    const nextContentTemplates = contentTypeId
      ? this.allContentTemplateOptions.filter(item => item.contentTypeId === contentTypeId)
      : this.allContentTemplateOptions;
    const nextFormatTemplates = contentTypeId
      ? this.allFormatTemplateOptions.filter(item => item.contentTypeId === contentTypeId)
      : this.allFormatTemplateOptions;

    this.contentTemplateOptions$.next(nextContentTemplates);
    this.formatTemplateOptions$.next(nextFormatTemplates);
  }

  private isDocumentType(contentTypeId: string): boolean {
    return (this.contentTypeMap.get(contentTypeId)?.isxml ?? '').toUpperCase() === 'Y';
  }
}
