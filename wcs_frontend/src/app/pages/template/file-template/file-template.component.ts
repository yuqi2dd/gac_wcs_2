import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormGroup } from '@angular/forms';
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
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';
import { NzUploadFile, NzUploadModule } from 'ng-zorro-antd/upload';

import {
  getFileTemplateAddFormConfig,
  getFileTemplateReuploadFormConfig
} from './file-template-form.config';
import { FileTemplateItem, FileTemplateOption, FileTemplateService } from './file-template.service';

@Component({
  selector: 'app-file-template',
  templateUrl: './file-template.component.html',
  styleUrls: ['./file-template.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    NzButtonModule,
    NzFormModule,
    NzIconModule,
    NzUploadModule,
    QueryFormComponent,
    DataListComponent,
    TranslatePipe
  ]
})
export class FileTemplateComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly fileUploadTpl = viewChild.required<TemplateRef<NzSafeAny>>('fileUploadTpl');

  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;
  dataList: FileTemplateItem[] = [];
  searchParam: Partial<Pick<FileTemplateItem, 'templateCode' | 'templateName' | 'templateType'>> = {};

  contentTypeOptions: SelectOption[] = [];
  uploadFileList = signal<NzUploadFile[]>([]);

  private destroyRef = inject(DestroyRef);
  private service = inject(FileTemplateService);
  private formModalService = inject(FormModalService);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private modalSrv = inject(NzModalService);
  private i18n = inject(I18nService);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.loadOptions();
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleParamsChange(params: Partial<Pick<FileTemplateItem, 'templateCode' | 'templateName' | 'templateType'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: Partial<Pick<FileTemplateItem, 'templateCode' | 'templateName' | 'templateType'>>): void {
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

  add(): void {
    this.resetUploadFile();
    const config = getFileTemplateAddFormConfig(this.contentTypeOptions, this.fileUploadTpl());
    this.formModalService
      .openAdd(config)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(formValue => {
        if (!formValue) {
          return;
        }
        const file = this.normalizeFileValue(formValue['file']);
        if (!file) {
          this.message.warning(this.i18n.translate('请选择模板文件'));
          return;
        }
        this.service
          .upload({
            templateCode: String(formValue['templateCode'] ?? '').trim(),
            templateName: String(formValue['templateName'] ?? '').trim(),
            templateType: String(formValue['templateType'] ?? '').trim(),
            file
          })
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      });
  }

  reupload(item: FileTemplateItem): void {
    this.resetUploadFile();
    const config = getFileTemplateReuploadFormConfig(this.contentTypeOptions, this.fileUploadTpl());
    const initialData: Record<string, NzSafeAny> = {
      templateCode: item.templateCode,
      templateName: item.templateName,
      templateType: item.templateType
    };
    this.formModalService
      .open(config, initialData)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(formValue => {
        if (!formValue) {
          return;
        }
        const file = this.normalizeFileValue(formValue['file']);
        if (!file) {
          this.message.warning(this.i18n.translate('请选择模板文件'));
          return;
        }
        this.service
          .reupload(item.templateCode, file)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      });
  }


  delete(item: FileTemplateItem): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('删除文档模板'),
      nzContent: this.i18n.translate('确认删除模板编号 {templateCode} 吗？', { templateCode: item.templateCode }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.service
          .delete(item.templateCode)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  createBeforeUpload(form: FormGroup) {
    return (file: NzUploadFile): boolean => {
      const fileName = (file.name || '').toLowerCase();
      if (!fileName.endsWith('.doc') && !fileName.endsWith('.docx')) {
        this.message.error(this.i18n.translate('仅支持 .doc/.docx 文件'));
        return false;
      }
      const fileSizeInMB = (file.size || 0) / (1024 * 1024);
      if (fileSizeInMB > 35) {
        this.message.error(this.i18n.translate('文件大小不能超过 {size}', { size: '35MB' }));
        return false;
      }

      form.patchValue({ file: file as unknown as File });
      form.get('file')?.markAsDirty();
      form.get('file')?.updateValueAndValidity();
      this.uploadFileList.set([file]);
      return false;
    };
  }

  handleRemoveFile(form: FormGroup): boolean {
    form.patchValue({ file: null });
    form.get('file')?.markAsDirty();
    form.get('file')?.updateValueAndValidity();
    this.uploadFileList.set([]);
    return true;
  }

  createRemoveHandler(form: FormGroup): () => boolean {
    return () => this.handleRemoveFile(form);
  }

  getFileErrorTip(field: NzSafeAny, form: FormGroup): string | undefined {
    const control = form.get(field?.field as string);
    if (!control || !control.dirty || !control.errors) {
      return undefined;
    }
    const messages = (field?.validationMessages ?? {}) as Record<string, string>;
    const errorKey = Object.keys(control.errors)[0];
    const messageKey = messages[errorKey];
    return messageKey ? this.i18n.translate(messageKey) : this.i18n.translate('格式不正确');
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        { field: 'templateCode', label: '模板编号', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'templateName', label: '模板名称', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'templateType', label: '模板类型', type: QueryFieldType.SELECT, placeholder: '请选择', isCollapsible: true, options: this.contentTypeOptions }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '模板编号', field: 'templateCode' },
        { title: '模板名称', field: 'templateName' },
        { title: '模板类型', field: 'templateTypeNameI18N' },
        { title: '模板路径', field: 'templatePath' },
        { title: '更新人', field: 'updateUserId' },
        { title: '更新时间', field: 'updateDt' },
        { title: '操作', tdTemplate: this.operationTpl() }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  private loadOptions(): void {
    this.service
      .options()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.contentTypeOptions = (res.contentTypes || []).map(option => this.mapOption(option));
        if (this.queryFormConfig) {
          this.queryFormConfig = {
            ...this.queryFormConfig,
            fields: this.queryFormConfig.fields.map(field => (field.field === 'templateType' ? { ...field, options: this.contentTypeOptions } : field))
          };
        }
        this.cdr.detectChanges();
      });
  }

  private mapOption(option: FileTemplateOption): SelectOption {
    return { label: option.label, value: option.value };
  }

  private normalizeFileValue(value: NzSafeAny): File | null {
    if (!value) {
      return null;
    }
    const uploadFile = value as NzUploadFile;
    return (uploadFile.originFileObj as File) || (value as File);
  }

  private resetUploadFile(): void {
    this.uploadFileList.set([]);
  }
}
