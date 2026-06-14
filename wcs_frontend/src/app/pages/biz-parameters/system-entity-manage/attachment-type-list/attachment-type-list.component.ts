import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { AttachmentTypeDetail, AttachmentTypeSaveRequest, AttachmentTypeService } from './attachment-type-list.service';

@Component({
  selector: 'app-attachment-type-list',
  templateUrl: './attachment-type-list.component.html',
  styleUrls: ['./attachment-type-list.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [CommonModule, NzButtonModule, DataListComponent, TranslatePipe]
})
export class AttachmentTypeListComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  tableConfig!: AntTableConfig;
  dataList: AttachmentTypeDetail[] = [];

  private readonly dataService = inject(AttachmentTypeService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly formModalService = inject(FormModalService);
  private readonly modalSrv = inject(NzModalService);
  private readonly i18n = inject(I18nService);

  ngOnInit(): void {
    this.initTable();
    this.getDataList();
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '附件类型代码', field: 'typId' },
        { title: '附件类型名称', field: 'typName' },
        { title: '附件类型描述', field: 'typDesc' },
        { title: '是否有效', field: 'isvalid' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 180 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  getDataList(params?: NzTableQueryParams): void {
    const pageIndex = params?.pageIndex || this.tableConfig.pageIndex || 1;
    const pageSize = params?.pageSize || this.tableConfig.pageSize || 10;
    this.tableConfig = { ...this.tableConfig, loading: true, pageIndex, pageSize };

    this.dataService
      .query(pageIndex, pageSize)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(res => {
        this.dataList = res.items || [];
        this.tableConfig = { ...this.tableConfig, total: res.total, pageIndex: res.page, pageSize: res.size };
        this.cdr.detectChanges();
      });
  }

  changePageSize(size: number): void {
    this.getDataList({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  reloadTable(): void {
    this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  add(): void {
    this.dataService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.formModalService
          .openAdd(this.getAddFormConfig())
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .add(formValue as AttachmentTypeSaveRequest)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  view(typId: string): void {
    this.dataService
      .detail(typId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        this.formModalService.open(this.getViewFormConfig(detail)).pipe(takeUntilDestroyed(this.destroyRef)).subscribe();
      });
  }

  edit(typId: string): void {
    this.dataService
      .preUpdate(typId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.formModalService
          .openEdit(this.getEditFormConfig(), { ...res.record } as Record<string, NzSafeAny>)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .update(formValue as AttachmentTypeSaveRequest)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(typId: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确定要删除该附件类型吗？'),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () =>
        this.dataService
          .remove({ typId: [typId] })
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }))
    });
  }

  private getAddFormConfig(): FormModalConfig {
    return {
      title: '新增附件类型',
      width: 560,
      submitText: '保存',
      fields: [
        { field: 'typId', label: '附件类型代码', type: FormFieldType.INPUT, required: true },
        { field: 'typName', label: '附件类型名称', type: FormFieldType.INPUT, required: true },
        { field: 'typDesc', label: '附件类型描述', type: FormFieldType.TEXTAREA, required: false },
        {
          field: 'isvalid',
          label: '是否有效',
          type: FormFieldType.SELECT,
          required: true,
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
      ...this.getAddFormConfig(),
      title: '编辑附件类型',
      fields: this.getAddFormConfig().fields.map(field => (field.field === 'typId' ? { ...field, disabled: true } : field))
    };
  }

  private getViewFormConfig(detail: AttachmentTypeDetail): FormModalConfig {
    return {
      ...this.getEditFormConfig(),
      title: '附件类型管理',
      initialData: { ...detail },
      hideDefaultButtons: true,
      fields: this.getEditFormConfig().fields.map(field => ({ ...field, disabled: true })),
      customButtons: [
        {
          text: this.i18n.translate('返回'),
          onClick: () => this.formModalService.getLastModalInstance()?.close()
        }
      ]
    };
  }
}
