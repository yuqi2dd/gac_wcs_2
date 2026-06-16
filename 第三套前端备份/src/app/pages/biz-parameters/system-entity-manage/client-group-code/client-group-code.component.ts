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

import { ClientGroupCodeDetail, ClientGroupCodeSaveRequest, ClientGroupCodeService } from './client-group-code.service';

@Component({
  selector: 'app-client-group-code',
  templateUrl: './client-group-code.component.html',
  styleUrls: ['./client-group-code.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [CommonModule, NzButtonModule, DataListComponent, TranslatePipe]
})
export class ClientGroupCodeComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  tableConfig!: AntTableConfig;
  dataList: ClientGroupCodeDetail[] = [];

  private readonly dataService = inject(ClientGroupCodeService);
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
        { title: '敏感客户群ID', field: 'clientGroupId' },
        { title: '标识名称', field: 'clientGroupName' },
        { title: '标识描述', field: 'description' },
        { title: '更新人', field: 'updateUserId' },
        { title: '更新时间', field: 'updateDt' },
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
              .add(formValue as ClientGroupCodeSaveRequest)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  view(clientGroupId: string): void {
    this.dataService
      .detail(clientGroupId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        this.formModalService.open(this.getViewFormConfig(detail)).pipe(takeUntilDestroyed(this.destroyRef)).subscribe();
      });
  }

  edit(clientGroupId: string): void {
    this.dataService
      .preUpdate(clientGroupId)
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
              .update(formValue as ClientGroupCodeSaveRequest)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(clientGroupId: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确定删除该敏感客户群标识吗？'),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () =>
        this.dataService
          .remove({ clientGroupId: [clientGroupId] })
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }))
    });
  }

  private getAddFormConfig(): FormModalConfig {
    return {
      title: '新增敏感客户群标识',
      width: 560,
      submitText: '保存',
      fields: [
        { field: 'clientGroupId', label: '敏感客户群ID', type: FormFieldType.INPUT, required: true },
        { field: 'clientGroupName', label: '标识名称', type: FormFieldType.INPUT, required: true },
        { field: 'description', label: '标识描述', type: FormFieldType.TEXTAREA, required: false }
      ]
    };
  }

  private getEditFormConfig(): FormModalConfig {
    return {
      ...this.getAddFormConfig(),
      title: '编辑敏感客户群标识',
      fields: [
        { field: 'clientGroupId', label: '敏感客户群ID', type: FormFieldType.INPUT, required: true, disabled: true },
        { field: 'clientGroupName', label: '标识名称', type: FormFieldType.INPUT, required: true },
        { field: 'description', label: '标识描述', type: FormFieldType.TEXTAREA, required: false },
        { field: 'updateUserId', label: '更新人', type: FormFieldType.INPUT, required: false, disabled: true },
        { field: 'updateDt', label: '更新时间', type: FormFieldType.INPUT, required: false, disabled: true }
      ]
    };
  }

  private getViewFormConfig(detail: ClientGroupCodeDetail): FormModalConfig {
    return {
      ...this.getEditFormConfig(),
      title: '敏感客户群标识详情',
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
