import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { SearchCommonVO } from '@core/services/types';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig, SelectOption } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import {
  getTextTemplateAddFormConfig,
  getTextTemplateEditFormConfig,
  getTextTemplateViewFormConfig
} from './text-template-form.config';
import { TemplateItem, TemplateOption, TextTemplateService } from './text-template.service';

@Component({
  selector: 'app-text-template',
  templateUrl: './text-template.component.html',
  styleUrls: ['./text-template.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, NzButtonModule, NzFormModule, NzInputModule, NzSelectModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class TextTemplateComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly documentTpl = viewChild.required<TemplateRef<NzSafeAny>>('documentTpl');
  readonly documentEnTpl = viewChild.required<TemplateRef<NzSafeAny>>('documentEnTpl');

  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;
  dataList: TemplateItem[] = [];
  searchParam: Partial<Pick<TemplateItem, 'contentTemplateId' | 'contentTemplateName' | 'contentTypeId' | 'msgTmpCode'>> = {};

  contentTypeOptions: SelectOption[] = [];
  placeholderOptions: TemplateOption[] = [];
  selectedPlaceholder = '';
  selectedPlaceholderEn = '';

  private destroyRef = inject(DestroyRef);
  private templateService = inject(TextTemplateService);
  private formModalService = inject(FormModalService);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);
  private modalSrv = inject(NzModalService);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.loadOptions();
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleParamsChange(params: Partial<Pick<TemplateItem, 'contentTemplateId' | 'contentTemplateName' | 'contentTypeId' | 'msgTmpCode'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: Partial<Pick<TemplateItem, 'contentTemplateId' | 'contentTemplateName' | 'contentTypeId' | 'msgTmpCode'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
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

  getDataList(query?: NzTableQueryParams): void {
    this.tableConfig = { ...this.tableConfig, loading: true };
    const req: SearchCommonVO<NzSafeAny> = {
      pageSize: this.tableConfig.pageSize,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      filters: this.searchParam
    };

    this.templateService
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

  view(contentTemplateId: string): void {
    this.templateService
      .detail(contentTemplateId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const config = getTextTemplateViewFormConfig(this.contentTypeOptions, this.documentTpl(), this.documentEnTpl());
        config.initialData = { ...detail } as Record<string, NzSafeAny>;
        this.formModalService.open(config).subscribe();
      });
  }

  add(): void {
    const config = getTextTemplateAddFormConfig(this.contentTypeOptions, this.documentTpl(), this.documentEnTpl());
    this.formModalService
      .openAdd(config)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(formValue => {
        if (!formValue) {
          return;
        }
        this.templateService
          .create(formValue)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      });
  }

  edit(contentTemplateId: string): void {
    this.templateService
      .detail(contentTemplateId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const config = getTextTemplateEditFormConfig(this.contentTypeOptions, this.documentTpl(), this.documentEnTpl());
        const initialData: Record<string, NzSafeAny> = { ...detail };
        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.templateService
              .update(contentTemplateId, formValue)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(contentTemplateId: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除模板？'),
      nzContent: this.i18n.translate('模板ID：{contentTemplateId}', { contentTemplateId }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.templateService
          .delete(contentTemplateId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  insertPlaceholder(form: NzSafeAny, fieldName: string, textarea: HTMLTextAreaElement): void {
    const selected = fieldName === 'contentTemplateDocumentEn' ? this.selectedPlaceholderEn : this.selectedPlaceholder;
    const value = String(selected ?? '').trim();
    if (!value) {
      this.message.warning(this.i18n.translate('请先选择占位符'));
      return;
    }
    const insertValue = `[[${value}]]`;
    const control = form.get(fieldName);
    const current = String(control?.value ?? '');

    const start = textarea.selectionStart ?? current.length;
    const end = textarea.selectionEnd ?? current.length;
    const nextValue = current.substring(0, start) + insertValue + current.substring(end);

    control?.setValue(nextValue);
    setTimeout(() => {
      textarea.focus();
      const cursor = start + insertValue.length;
      textarea.setSelectionRange(cursor, cursor);
    }, 0);
  }

  getDocumentError(field: NzSafeAny, control: NzSafeAny): string {
    if (!control?.errors) {
      return '';
    }
    const errorKey = Object.keys(control.errors)[0];
    const msgKey = field?.validationMessages?.[errorKey] ?? field?.errorTip;
    return msgKey ? this.i18n.translate(msgKey) : this.i18n.translate('操作失败');
  }

  private loadOptions(): void {
    this.templateService
      .options()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.contentTypeOptions = (res.contentTypes || []).map(item => ({ label: item.label, value: item.value }));
        this.placeholderOptions = res.placeholders || [];
        this.updateQueryFormOptions();
        this.cdr.detectChanges();
      });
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

  private initQueryForm(): void {
    this.queryFormConfig = {
      defaultCollapsed: true,
      fields: [
        { field: 'contentTemplateId', label: '模板ID', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'contentTemplateName', label: '模板名称', type: QueryFieldType.INPUT, placeholder: '请输入' },
        {
          field: 'contentTypeId',
          label: '模板类型',
          type: QueryFieldType.SELECT,
          placeholder: '请选择',
          options: this.contentTypeOptions,
          allowClear: true
        },
        { field: 'msgTmpCode', label: '模板标识', type: QueryFieldType.INPUT, placeholder: '请输入', isCollapsible: true }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '模板ID', field: 'contentTemplateId' },
        { title: '模板名称', field: 'contentTemplateNameI18N' },
        { title: '模板类型', field: 'contentTypeNameI18N' },
        { title: '模板标识', field: 'msgTmpCode' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 200 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }
}
