import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, computed, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@app/core/services/common/i18n.service';
import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { FormModalService } from '@app/shared/components/form-modal/form-modal.service';
import { FormSelectOption } from '@app/shared/components/form-modal/form-modal.types';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzModalRef, NzModalService } from 'ng-zorro-antd/modal';

import { getOutboundPhoneMappingAddFormConfig } from './outbound-phone-form.config';
import { OutboundPhoneCategoryMappingAddRequest, OutboundPhoneCategoryMappingPreAddResponse, OutboundPhoneCategoryMappingRow, OutboundPhoneService } from './outbound-phone.service';

const I18N = {
  confirmDelete: '\u786e\u8ba4\u5220\u9664',
  deleteMappingPrompt: '\u786e\u8ba4\u5220\u9664\u5916\u547c\u53f7\u7801\u961f\u5217\u6620\u5c04 {id}',
  confirm: '\u786e\u8ba4',
  cancel: '\u53d6\u6d88',
  taskCategoryId: '\u4efb\u52a1\u961f\u5217 ID',
  taskCategoryName: '\u4efb\u52a1\u961f\u5217\u540d\u79f0',
  phoneNo: '\u5916\u547c\u53f7\u7801',
  operation: '\u64cd\u4f5c'
} as const;

@Component({
  selector: 'app-outbound-phone-mapping-modal',
  standalone: true,
  templateUrl: './outbound-phone-mapping-modal.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, DataListComponent, NzButtonModule, TranslatePipe]
})
export class OutboundPhoneMappingModalComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  tableConfig!: AntTableConfig;
  dataList: OutboundPhoneCategoryMappingRow[] = [];

  private readonly currentLocale = computed(() => this.i18n.locale());
  private readonly outboundPhoneService = inject(OutboundPhoneService);
  private readonly formModalService = inject(FormModalService);
  private readonly modalRef = inject(NzModalRef);
  private readonly modal = inject(NzModalService);
  private readonly i18n = inject(I18nService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.initTable();
    this.loadMappings();
  }

  add(): void {
    this.outboundPhoneService
      .mappingPreAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        this.formModalService
          .openAdd(getOutboundPhoneMappingAddFormConfig(this.toPhoneOptions(preAdd), this.toTaskCategoryOptions(preAdd)))
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.outboundPhoneService
              .addMapping(formValue as OutboundPhoneCategoryMappingAddRequest)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.loadMappings());
          });
      });
  }

  delete(id: string): void {
    this.modal.confirm({
      nzTitle: this.i18n.translate(I18N.confirmDelete),
      nzContent: this.i18n.translate(I18N.deleteMappingPrompt, { id }),
      nzOkText: this.i18n.translate(I18N.confirm),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate(I18N.cancel),
      nzOnOk: () => {
        this.outboundPhoneService
          .deleteMapping(id)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.loadMappings());
      }
    });
  }

  close(): void {
    this.modalRef.close();
  }

  reloadTable(): void {
    this.loadMappings();
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: I18N.taskCategoryId, field: 'taskCategoryId' },
        { title: I18N.taskCategoryName, field: this.currentLocale() === 'en-US' ? 'taskCategoryNameEn' : 'taskCategoryNameCn' },
        { title: I18N.phoneNo, field: 'phoneNo' },
        { title: I18N.operation, tdTemplate: this.operationTpl(), width: 100 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 20,
      showCheckbox: false,
      loading: false
    };
  }

  private loadMappings(): void {
    this.tableConfig = { ...this.tableConfig, loading: true };
    this.outboundPhoneService
      .queryMappings()
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(rows => {
        this.dataList = rows || [];
        this.tableConfig = { ...this.tableConfig, total: this.dataList.length };
        this.cdr.detectChanges();
      });
  }

  private toPhoneOptions(preAdd: OutboundPhoneCategoryMappingPreAddResponse): FormSelectOption[] {
    return (preAdd.phoneOptions || []).map(item => ({
      value: item.value,
      label: item.value
    }));
  }

  private toTaskCategoryOptions(preAdd: OutboundPhoneCategoryMappingPreAddResponse): FormSelectOption[] {
    return (preAdd.taskCategoryOptions || []).map(item => ({
      value: item.taskCategoryId,
      label: this.currentLocale() === 'en-US' ? item.taskCategoryNameEn || item.taskCategoryId : item.taskCategoryNameCn || item.taskCategoryId
    }));
  }
}
