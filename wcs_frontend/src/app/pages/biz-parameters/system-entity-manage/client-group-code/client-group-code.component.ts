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

import { ClientGroupCodeService, ClientGroupCodeDetail, ClientGroupCodeAddRequest, ClientGroupCodeUpdateRequest, ClientGroupCodeDeleteRequest } from './client-group-code.service';

@Component({
  selector: 'app-client-group-code',
  templateUrl: './client-group-code.component.html',
  styleUrls: ['./client-group-code.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [CommonModule, NzButtonModule, NzCardModule, NzIconModule, NzGridModule, NzDividerModule, NzModalModule, DataListComponent, TranslatePipe]
})
export class ClientGroupCodeComponent implements OnInit, AfterViewInit {
  // eslint-disable-next-line @typescript-eslint/naming-convention
  _onReuseInit(): void {
    this.loadData();
  }

  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly tableBtns = viewChild.required<TemplateRef<NzSafeAny>>('tableBtns');

  loading = false;
  selectedClientGroupId: string | null = null;

  currentTableConfig!: AntTableConfig;
  dataList: ClientGroupCodeDetail[] = [];

  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private modal = inject(NzModalService);
  private clientGroupCodeService = inject(ClientGroupCodeService);
  private formModalService = inject(FormModalService);
  private i18n = inject(I18nService);

  ngOnInit(): void {
    this.initTable();
    this.loadData();
  }

  ngAfterViewInit(): void {
    this.cdr.detectChanges();
  }

  onQueryParamsChange(params: NzTableQueryParams): void {
    const { pageIndex, pageSize } = params;
    this.loadData({ pageIndex, pageSize });
  }

  loadData(page: { pageIndex: number; pageSize: number } = { pageIndex: 1, pageSize: 10 }): void {
    this.loading = true;
    this.currentTableConfig.loading = true;
    this.clientGroupCodeService
      .query({ page: page.pageIndex, size: page.pageSize })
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
          clientGroupId: formValue.clientGroupId,
          clientGroupName: formValue.groupName,
          description: formValue.description
        } as ClientGroupCodeAddRequest;
        this.loading = true;
        this.clientGroupCodeService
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

  view(clientGroupId: string): void {
    this.selectedClientGroupId = clientGroupId;
    this.loading = true;
    this.clientGroupCodeService
      .getDetail(clientGroupId)
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(detail => {
        const config = this.getViewFormConfig(clientGroupId);
        this.patchInitialValues(config, detail);
        this.formModalService.open(config).pipe(takeUntilDestroyed(this.destroyRef)).subscribe();
      });
  }

  edit(clientGroupId: string): void {
    this.selectedClientGroupId = clientGroupId;
    this.loading = true;
    this.clientGroupCodeService
      .getDetail(clientGroupId)
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(detail => {
        const config = this.getEditFormConfig(clientGroupId);
        this.patchInitialValues(config, detail);
        this.formModalService
          .open(config)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }

            const req = { ...formValue, clientGroupId } as ClientGroupCodeUpdateRequest;
            this.loading = true;
            this.clientGroupCodeService
              .update(req)
              .pipe(
                finalize(() => {
                  this.loading = false;
                  this.cdr.detectChanges();
                }),
                takeUntilDestroyed(this.destroyRef)
              )
              .subscribe(() => {
                this.message.success(this.i18n.translate('更新成功'));
                this.loadData();
              });
          });
      });
  }

  deleteItem(clientGroupId: string): void {
    this.modal.confirm({
      nzTitle: this.i18n.translate('确定删除该敏感客户群标识吗？'),
      nzContent: '',
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        const req: ClientGroupCodeDeleteRequest = { clientGroupId: [clientGroupId] };
        this.loading = true;
        this.clientGroupCodeService
          .remove(req)
          .pipe(
            finalize(() => {
              this.loading = false;
              this.cdr.detectChanges();
            }),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe(() => {
            this.message.success(this.i18n.translate('删除成功'));
            this.loadData();
          });
      }
    });
  }

  private patchInitialValues(config: FormModalConfig, data: Record<string, NzSafeAny>): void {
    config.fields.forEach(field => {
      if (data[field.field] !== undefined) {
        field.initialValue = data[field.field];
      }
    });
  }

  private getBaseFormConfig(): FormModalConfig {
    return {
      title: '', // Will be set by caller
      width: 500,
      submitText: '保存',
      fields: [
        {
          field: 'groupName',
          label: '标识名称',
          type: FormFieldType.INPUT,
          required: true
        },
        {
          field: 'description',
          label: '标识描述',
          type: FormFieldType.TEXTAREA,
          required: false
        },
        {
          field: 'updateUserId',
          label: '更新人',
          type: FormFieldType.INPUT,
          required: false,
          disabled: true
        },
        {
          field: 'updateDt',
          label: '更新时间',
          type: FormFieldType.INPUT,
          required: false,
          disabled: true
        }
      ]
    };
  }

  private getAddFormConfig(): FormModalConfig {
    const config = this.getBaseFormConfig();
    config.title = '新增敏感客户群标识';
    config.fields.unshift({
      field: 'clientGroupId',
      label: '敏感客户群ID',
      type: FormFieldType.INPUT,
      required: true
    });
    return config;
  }

  private getEditFormConfig(clientGroupId: string): FormModalConfig {
    const config = this.getBaseFormConfig();
    config.title = '编辑敏感客户群标识';
    config.fields.unshift({
      field: 'clientGroupId',
      label: '敏感客户群ID',
      type: FormFieldType.INPUT,
      required: true,
      disabled: true // PK is not editable
    });
    return config;
  }

  private getViewFormConfig(clientGroupId: string): FormModalConfig {
    const config = this.getEditFormConfig(clientGroupId);
    config.title = '敏感客户群标识详情';
    config.fields.forEach(field => (field.disabled = true));
    config.hideDefaultButtons = true;
    config.customButtons = [
      {
        text: this.i18n.translate('返回'),
        onClick: () => this.formModalService.getLastModalInstance()?.close()
      },
      {
        text: this.i18n.translate('编辑'),
        type: 'primary',
        onClick: () => {
          this.formModalService.getLastModalInstance()?.close();
          this.edit(clientGroupId);
        }
      }
    ];
    return config;
  }

  private initTable(): void {
    this.currentTableConfig = {
      headers: [
        { title: '操作', width: 180, tdTemplate: this.operationTpl() },
        { title: '敏感客户群ID', field: 'clientGroupId', width: 120 },
        { title: '标识名称', field: 'groupName', width: 120 },
        { title: '标识描述', field: 'description' },
        { title: '更新人', field: 'updateUserId', width: 100 },
        { title: '更新时间', field: 'updateDt', width: 150 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showPagination: true,
      loading: true
    };
  }
}
