import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnDestroy, OnInit, TemplateRef, computed, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Subscription, throwError } from 'rxjs';
import { finalize, switchMap } from 'rxjs/operators';

import { I18nService } from '@app/core/services/common/i18n.service';
import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { FormModalService } from '@app/shared/components/form-modal/form-modal.service';
import { FormSelectOption } from '@app/shared/components/form-modal/form-modal.types';
import { QueryFormComponent } from '@app/shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig, SelectOption } from '@app/shared/components/query-form/query-form.types';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getOutboundPhoneAddFormConfig, getOutboundPhoneEditFormConfig, getOutboundPhoneViewFormConfig } from './outbound-phone-form.config';
import { OutboundPhoneMappingModalComponent } from './outbound-phone-mapping-modal.component';
import { OutboundPhonePageControl, OutboundPhonePreAddResponse, OutboundPhoneQueryFilters, OutboundPhoneRow, OutboundPhoneSaveRequest, OutboundPhoneService } from './outbound-phone.service';

const I18N = {
  refreshSuccess: '\u5237\u65b0\u6210\u529f',
  confirmDelete: '\u786e\u8ba4\u5220\u9664',
  confirm: '\u786e\u8ba4',
  cancel: '\u53d6\u6d88',
  deletePhonePrompt: '\u786e\u8ba4\u5220\u9664\u5916\u547c\u53f7\u7801\u914d\u7f6e {sapId} \u5417\uff1f',
  mappingTitle: '\u5916\u547c\u53f7\u7801\u961f\u5217\u914d\u7f6e',
  phoneNo: '\u5916\u547c\u53f7\u7801',
  isValid: '\u662f\u5426\u6709\u6548',
  updateUserId: '\u66f4\u65b0\u7528\u6237',
  updateDt: '\u66f4\u65b0\u65e5\u671f',
  placeholderInput: '\u8bf7\u8f93\u5165',
  placeholderSelect: '\u8bf7\u9009\u62e9',
  yes: '\u662f',
  no: '\u5426',
  duplicatePhone: '\u5916\u547c\u53f7\u7801\u5df2\u5b58\u5728'
} as const;

@Component({
  selector: 'app-outbound-phone',
  templateUrl: './outbound-phone.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class OutboundPhoneComponent implements OnInit, OnDestroy {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;
  dataList: OutboundPhoneRow[] = [];
  searchParam: OutboundPhoneQueryFilters = {};

  private readonly currentLocale = computed(() => this.i18n.locale());
  private readonly dataService = inject(OutboundPhoneService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly message = inject(NzMessageService);
  private readonly i18n = inject(I18nService);
  private readonly formModalService = inject(FormModalService);
  private readonly modalSrv = inject(NzModalService);
  private localeSub?: Subscription;
  private validOptions: SelectOption[] = [];

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.loadOptionCache();
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
    this.localeSub = this.i18n.locale$.subscribe(() => {
      this.initQueryForm();
      this.initTable();
      this.dataList = this.mapRows(this.dataList);
      this.cdr.detectChanges();
    });
  }

  ngOnDestroy(): void {
    this.localeSub?.unsubscribe();
  }

  handleParamsChange(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...(params as OutboundPhoneQueryFilters) };
    this.cdr.detectChanges();
  }

  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...(params as OutboundPhoneQueryFilters) };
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
    this.message.info(this.i18n.translate(I18N.refreshSuccess));
    this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  getDataList(e?: NzTableQueryParams): void {
    const pageIndex = e?.pageIndex || this.tableConfig.pageIndex || 1;
    const pageSize = e?.pageSize || this.tableConfig.pageSize || 10;
    const params: OutboundPhonePageControl = { page: pageIndex, size: pageSize, filters: this.searchParam };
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
        this.dataList = this.mapRows(res.items || []);
        this.tableConfig = { ...this.tableConfig, total: res.total, pageIndex: res.page, pageSize: res.size };
        this.cdr.detectChanges();
      });
  }

  add(): void {
    this.dataService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        this.applyPreAddOptions(preAdd);
        this.formModalService
          .openAdd(getOutboundPhoneAddFormConfig(this.validOptions as FormSelectOption[]))
          .pipe(
            switchMap(formValue => this.validateAndSubmit(formValue as OutboundPhoneSaveRequest | undefined, false)),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe({
            next: () => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }),
            error: err => this.showFormError(err)
          });
      });
  }

  view(sapId: string): void {
    this.dataService
      .preAdd()
      .pipe(
        switchMap(preAdd => {
          this.applyPreAddOptions(preAdd);
          return this.dataService.getDetail(sapId);
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(detail => {
        const config = getOutboundPhoneViewFormConfig(this.validOptions as FormSelectOption[]);
        config.initialData = detail as unknown as Record<string, NzSafeAny>;
        this.formModalService.open(config).pipe(takeUntilDestroyed(this.destroyRef)).subscribe();
      });
  }

  edit(sapId: string): void {
    this.dataService
      .preUpdate(sapId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preUpdate => {
        this.applyPreAddOptions({ validOptions: preUpdate.validOptions });
        this.formModalService
          .openEdit(getOutboundPhoneEditFormConfig(this.validOptions as FormSelectOption[]), preUpdate.outboundPhone as unknown as Record<string, NzSafeAny>)
          .pipe(
            switchMap(formValue => this.validateAndSubmit(formValue as OutboundPhoneSaveRequest | undefined, true)),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe({
            next: () => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }),
            error: err => this.showFormError(err)
          });
      });
  }

  delete(sapId: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate(I18N.confirmDelete),
      nzContent: this.i18n.translate(I18N.deletePhonePrompt, { sapId }),
      nzOkText: this.i18n.translate(I18N.confirm),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate(I18N.cancel),
      nzOnOk: () => {
        this.dataService
          .delete(sapId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  openMappings(): void {
    this.modalSrv.create({
      nzTitle: this.i18n.translate(I18N.mappingTitle),
      nzContent: OutboundPhoneMappingModalComponent,
      nzFooter: null,
      nzWidth: 960,
      nzMaskClosable: false
    });
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: false,
      fields: [
        { field: 'phoneNo', label: I18N.phoneNo, type: QueryFieldType.INPUT, placeholder: I18N.placeholderInput, allowClear: true },
        { field: 'isValid', label: I18N.isValid, type: QueryFieldType.SELECT, placeholder: I18N.placeholderSelect, options: this.validOptions, allowClear: true },
        { field: 'updateUserId', label: I18N.updateUserId, type: QueryFieldType.INPUT, placeholder: I18N.placeholderInput, allowClear: true }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: I18N.phoneNo, field: 'phoneNo' },
        { title: I18N.isValid, field: 'isValidLabel' },
        { title: I18N.updateUserId, field: 'updateUserId' },
        { title: I18N.updateDt, field: 'updateDt' },
        { title: '\u64cd\u4f5c', tdTemplate: this.operationTpl(), width: 180 }
      ],
      total: this.tableConfig?.total ?? 0,
      pageIndex: this.tableConfig?.pageIndex ?? 1,
      pageSize: this.tableConfig?.pageSize ?? 10,
      showCheckbox: false,
      loading: this.tableConfig?.loading ?? false
    };
  }

  private loadOptionCache(): void {
    this.dataService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        this.applyPreAddOptions(preAdd);
        this.initQueryForm();
        this.cdr.detectChanges();
      });
  }

  private applyPreAddOptions(preAdd: OutboundPhonePreAddResponse): void {
    this.validOptions = (preAdd.validOptions || []).map(item => ({
      value: item.value,
      label: this.currentLocale() === 'en-US' ? item.labelEn : item.labelCn
    }));
  }

  private mapRows(rows: OutboundPhoneRow[]): OutboundPhoneRow[] {
    return (rows || []).map(row => ({
      ...row,
      isValidLabel: row.isValid === 'Y' ? this.i18n.translate(I18N.yes) : this.i18n.translate(I18N.no)
    }));
  }

  private validateAndSubmit(formValue: OutboundPhoneSaveRequest | undefined, editing: boolean) {
    if (!formValue) {
      return throwError(() => new Error('FORM_CANCELLED'));
    }
    return this.dataService.checkPhoneNo(String(formValue.phoneNo || ''), editing ? formValue.sapId : null).pipe(
      switchMap(check => {
        if (check.exists) {
          return throwError(() => new Error(I18N.duplicatePhone));
        }
        return editing ? this.dataService.update(formValue) : this.dataService.create(formValue);
      })
    );
  }

  private showFormError(err: unknown): void {
    if (err instanceof Error && err.message === 'FORM_CANCELLED') {
      return;
    }
    if (err instanceof Error && err.message) {
      this.message.error(this.i18n.translate(err.message));
    }
  }
}
