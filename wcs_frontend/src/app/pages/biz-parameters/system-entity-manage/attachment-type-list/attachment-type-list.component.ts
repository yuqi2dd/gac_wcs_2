import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, OnInit, DestroyRef, AfterViewInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzDividerModule } from 'ng-zorro-antd/divider';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalModule, NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { SystemEntityManageService, AttachmentTypeDetail, AttachmentTypeAddRequest, AttachmentTypeDeleteRequest } from './attachment-type-list.service';

@Component({
  selector: 'app-attachment-type-list',
  templateUrl: './attachment-type-list.component.html',
  styleUrls: ['./attachment-type-list.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [CommonModule, NzButtonModule, NzCardModule, NzIconModule, NzGridModule, NzDividerModule, NzModalModule, DataListComponent, TranslatePipe]
})
export class AttachmentTypeListComponent implements OnInit, AfterViewInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly tableBtns = viewChild.required<TemplateRef<NzSafeAny>>('tableBtns');

  loading = false;
  selectedAttachmentTypeId: string | null = null;

  currentTableConfig!: AntTableConfig;
  dataList: AttachmentTypeDetail[] = [];

  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private modal = inject(NzModalService);
  private systemEntityManageService = inject(SystemEntityManageService);
  private formModalService = inject(FormModalService);
  private i18n = inject(I18nService);

  ngOnInit(): void {
    // Initialize with an empty config to make the *ngIf in the template true
    this.currentTableConfig = {
      headers: [],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showPagination: true,
      loading: true
    };
    this.loadData();
  }

  ngAfterViewInit(): void {
    // Now that the view is initialized, the templates are available
    this.initTable();
    this.cdr.detectChanges();
  }

  onSelectAttachmentType(attachmentTypeId: string): void {
    this.selectedAttachmentTypeId = attachmentTypeId;
  }

  add(): void {
    const config = this.getAddFormConfig();
    this.formModalService
      .openAdd(config)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(formValue => {
        if (!formValue) {
          return;
        }

        const req = {
          typName: String(formValue['attachmentTypeName'] ?? ''),
          isvalid: String(formValue['status'] ?? 'N') as 'Y' | 'N',
          typId: String(formValue['attachmentTypeId'] ?? ''),
          typDesc: formValue['description'] ? String(formValue['description']) : null
        } as AttachmentTypeAddRequest;
        this.loading = true;
        this.systemEntityManageService
          .add(req)
          .pipe(
            finalize(() => {
              this.loading = false;
              this.cdr.detectChanges();
            }),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe(() => {
            this.message.success(this.i18n.translate('新增成功'));
            this.loadData();
          });
      });
  }

  deleteItem(attachmentTypeId: string): void {
    this.delete(attachmentTypeId);
  }

  view(attachmentTypeId: string): void {
    this.selectedAttachmentTypeId = attachmentTypeId;

    if (!this.selectedAttachmentTypeId) {
      this.message.warning(this.i18n.translate('请先选择一条记录'));
      return;
    }

    this.loading = true;
    this.systemEntityManageService
      .getDetail(this.selectedAttachmentTypeId)
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(detail => {
        const config = this.getViewFormConfig(attachmentTypeId);
        this.patchInitialValues(config, detail); // ← 注入数据
        this.formModalService.open(config, detail).pipe(takeUntilDestroyed(this.destroyRef)).subscribe();
      });
  }

  edit(attachmentTypeId: string): void {
    this.selectedAttachmentTypeId = attachmentTypeId;

    if (!this.selectedAttachmentTypeId) {
      this.message.warning(this.i18n.translate('请先选择一条记录'));
      return;
    }

    this.loading = true;
    this.systemEntityManageService
      .getDetail(this.selectedAttachmentTypeId)
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(detail => {
        const config = this.getEditFormConfig();
        this.patchInitialValues(config, detail); // ← 注入数据
        this.formModalService
          .open(config, detail)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) return;

            const fv = (formValue ?? {}) as Record<string, NzSafeAny>;
            const req: AttachmentTypeAddRequest = {
              typName: String(fv['attachmentTypeName'] ?? ''),
              isvalid: String(fv['status'] ?? 'N') as 'Y' | 'N',
              typId: String(fv['attachmentTypeId'] ?? ''),
              typDesc: fv['description'] ? String(fv['description']) : null
            };

            this.loading = true;
            this.systemEntityManageService
              .update(this.selectedAttachmentTypeId!, req)
              .pipe(
                finalize(() => {
                  this.loading = false;
                  this.cdr.detectChanges();
                }),
                takeUntilDestroyed(this.destroyRef)
              )
              .subscribe(() => {
                this.message.success(this.i18n.translate('保存成功'));
                this.loadData();
              });
          });
      });
  }

  // ★ 通用方法：将数据注入到表单字段的 initialValue
  private patchInitialValues(config: FormModalConfig, data: Record<string, NzSafeAny>): void {
    config.fields.forEach(field => {
      if (data[field.field] !== undefined) {
        field.initialValue = data[field.field];
      }
    });
  }

  delete(attachmentTypeId: string | null): void {
    if (!attachmentTypeId) {
      this.message.warning(this.i18n.translate('请先选择一条记录'));
      return;
    }

    this.modal.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确定要删除该附件类型吗？'),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        const req: AttachmentTypeDeleteRequest = { typId: [attachmentTypeId] };
        this.loading = true;
        this.systemEntityManageService
          .delete(req)
          .pipe(
            finalize(() => {
              this.loading = false;
              this.cdr.detectChanges();
            }),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe(() => {
            this.message.success(this.i18n.translate('删除成功'));
            this.selectedAttachmentTypeId = null;
            this.loadData();
          });
      }
    });
  }

  onQueryParamsChange(params: NzTableQueryParams): void {
    const { pageIndex, pageSize } = params;
    this.loadData({ pageIndex, pageSize });
  }

  private loadData(page: { pageIndex: number; pageSize: number } = { pageIndex: 1, pageSize: 10 }): void {
    this.loading = true;
    this.currentTableConfig.loading = true;
    this.systemEntityManageService
      .query(page)
      .pipe(
        finalize(() => {
          this.loading = false;
          this.currentTableConfig.loading = false;
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(res => {
        this.dataList = res.list || [];
        this.currentTableConfig.total = res.total;
        this.currentTableConfig.pageIndex = page.pageIndex;
        this.currentTableConfig.pageSize = page.pageSize;
      });
  }

  private getAddFormConfig(): FormModalConfig {
    return {
      title: '代码管理',
      width: 600,
      defaultLabelSpan: 8,
      defaultControlSpan: 16,
      submitText: '保存',
      fields: [
        {
          field: 'attachmentTypeId',
          label: '附件类型代码',
          type: FormFieldType.INPUT,
          required: true
        },
        {
          field: 'attachmentTypeName',
          label: '附件类型名称',
          type: FormFieldType.INPUT,
          required: false
        },
        {
          field: 'description',
          label: '附件类型描述',
          type: FormFieldType.TEXTAREA,
          required: false
        },
        {
          field: 'status',
          label: '是否有效',
          type: FormFieldType.SELECT,
          required: false,
          initialValue: 'Y',
          selectOptions: [
            { label: '是', value: 'Y' },
            { label: '否', value: 'N' }
          ]
        }
      ]
    };
  }

  private getEditFormConfig(): FormModalConfig {
    return {
      title: '代码管理',
      width: 600,
      defaultLabelSpan: 8,
      defaultControlSpan: 16,
      submitText: '保存',
      fields: [
        {
          field: 'attachmentTypeId',
          label: '附件类型代码',
          type: FormFieldType.INPUT,
          required: true
        },
        {
          field: 'attachmentTypeName',
          label: '附件类型名称',
          type: FormFieldType.INPUT,
          required: false
        },
        {
          field: 'description',
          label: '附件类型描述',
          type: FormFieldType.TEXTAREA,
          required: false
        },
        {
          field: 'status',
          label: '是否有效',
          type: FormFieldType.SELECT,
          required: false,
          selectOptions: [
            { label: '是', value: 'Y' },
            { label: '否', value: 'N' }
          ]
        }
      ]
    };
  }

  private getViewFormConfig(attachmentTypeId: string): FormModalConfig {
    return {
      title: '代码管理',
      width: 600,
      defaultLabelSpan: 8,
      defaultControlSpan: 16,
      fields: this.getEditFormConfig().fields.map(field => ({ ...field, disabled: true })),
      hideDefaultButtons: true,
      customButtons: [
        {
          text: this.i18n.translate('返回'),
          onClick: () => {
            this.formModalService.getLastModalInstance()?.close();
          }
        },
        {
          text: this.i18n.translate('编辑'),
          type: 'primary',
          onClick: () => {
            this.formModalService.getLastModalInstance()?.close();
            this.edit(attachmentTypeId);
          }
        }
      ]
    };
  }

  private initTable(): void {
    this.currentTableConfig.headers = [
      { title: '操作', width: 180, tdTemplate: this.operationTpl() },
      {
        title: '附件类型代码',
        field: 'attachmentTypeId',
        width: 200
      },
      {
        title: '附件类型名称',
        field: 'attachmentTypeName',
        width: 250
      },
      { title: '是否有效', field: 'status', width: 120 }
    ];
  }
}
