import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@app/core/services/common/i18n.service';
import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { FormModalService } from '@app/shared/components/form-modal/form-modal.service';
import { FormModalConfig } from '@app/shared/components/form-modal/form-modal.types';
import { QueryFormComponent } from '@app/shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@app/shared/components/query-form/query-form.types';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getAccountEventCodeAddFormConfig, getAccountEventCodeEditFormConfig, getAccountEventCodeViewFormConfig } from './account-event-code-form.config';
import { AccountEventCode, AccountEventCodeSearchParam, AccountEventCodeService, PageControl } from './account-event-code.service';

@Component({
  selector: 'app-account-event-code',
  templateUrl: './account-event-code.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class AccountEventCodeComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;
  dataList: AccountEventCode[] = [];
  searchParam: AccountEventCodeSearchParam = {};

  private readonly dataService = inject(AccountEventCodeService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly message = inject(NzMessageService);
  private readonly i18n = inject(I18nService);
  private readonly formModalService = inject(FormModalService);
  private readonly modalSrv = inject(NzModalService);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        { field: 'mainEventDec', label: '主事件描述', type: QueryFieldType.INPUT, allowClear: true },
        { field: 'subEventDec', label: '子事件描述', type: QueryFieldType.INPUT, allowClear: true },
        { field: 'amountDec', label: 'Amount编号描述', type: QueryFieldType.INPUT, allowClear: true },
        { field: 'updateUserId', label: '更新人', type: QueryFieldType.INPUT, allowClear: true, isCollapsible: true }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '主键', field: 'eventKey' },
        { title: '主事件编号', field: 'mainEventType' },
        { title: '主事件描述', field: 'mainEventDec' },
        { title: '子事件编号', field: 'subEventType' },
        { title: '子事件描述', field: 'subEventDec' },
        { title: 'Amount编号', field: 'amountCode' },
        { title: 'Amount编号描述', field: 'amountDec' },
        { title: '更新人', field: 'updateUserId' },
        { title: '更新时间', field: 'updateDt' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 180 }
      ],
      total: this.tableConfig?.total ?? 0,
      pageIndex: this.tableConfig?.pageIndex ?? 1,
      pageSize: this.tableConfig?.pageSize ?? 10,
      showCheckbox: false,
      loading: this.tableConfig?.loading ?? false
    };
  }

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
        this.dataList = res.items || [];
        this.tableConfig = { ...this.tableConfig, total: res.total, pageIndex: res.page, pageSize: res.size };
        this.cdr.detectChanges();
      });
  }

  handleParamsChange(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...(params as AccountEventCodeSearchParam) };
    this.cdr.detectChanges();
  }

  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...(params as AccountEventCodeSearchParam) };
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

  add(): void {
    this.dataService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.formModalService
          .openAdd(this.buildAddFormConfig())
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .create(formValue as AccountEventCode)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  view(eventKey: string): void {
    this.dataService
      .getDetail(eventKey)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const cfg = getAccountEventCodeViewFormConfig();
        cfg.initialData = { ...detail } as Record<string, NzSafeAny>;
        this.formModalService.open(cfg).pipe(takeUntilDestroyed(this.destroyRef)).subscribe();
      });
  }

  edit(eventKey: string): void {
    this.dataService
      .preUpdate(eventKey)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        this.formModalService
          .openEdit(getAccountEventCodeEditFormConfig(), { ...detail.accountEventCode } as Record<string, NzSafeAny>)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .update(formValue as AccountEventCode)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(eventKey: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('accountEventCode.deleteConfirm', { eventKey }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.dataService
          .delete(eventKey)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  private buildAddFormConfig(): FormModalConfig {
    const config = getAccountEventCodeAddFormConfig();
    return {
      ...config,
      beforeSubmit: formValue => this.normalizeFormValue(formValue)
    };
  }

  private buildEditFormConfig(): FormModalConfig {
    const config = getAccountEventCodeEditFormConfig();
    return {
      ...config,
      beforeSubmit: formValue => this.normalizeFormValue(formValue)
    };
  }

  private normalizeFormValue(formValue: Record<string, NzSafeAny>): Record<string, NzSafeAny> {
    const normalizeText = (value: NzSafeAny): string => String(value ?? '').trim();
    const normalizeOptional = (value: NzSafeAny): string | null => {
      const normalized = normalizeText(value);
      return normalized ? normalized : null;
    };

    return {
      eventKey: normalizeText(formValue['eventKey']).toUpperCase(),
      mainEventType: normalizeText(formValue['mainEventType']),
      mainEventDec: normalizeOptional(formValue['mainEventDec']),
      subEventType: normalizeText(formValue['subEventType']),
      subEventDec: normalizeOptional(formValue['subEventDec']),
      amountCode: normalizeText(formValue['amountCode']),
      amountDec: normalizeOptional(formValue['amountDec'])
    };
  }
}
