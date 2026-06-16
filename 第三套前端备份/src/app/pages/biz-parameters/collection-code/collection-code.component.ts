import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { FormModalConfig } from '@shared/components/form-modal/form-modal.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import {
  COLLECTION_CASE_TYPE_FIELDS,
  getCollectionCodeAddFormConfig,
  getCollectionCodeEditFormConfig,
  getCollectionCodeViewFormConfig
} from './collection-code-form.config';
import {
  CollectionCodeDetail,
  CollectionCodeSaveRequest,
  CollectionCodeService
} from './collection-code.service';

@Component({
  selector: 'app-collection-code',
  templateUrl: './collection-code.component.html',
  styleUrls: ['./collection-code.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [CommonModule, NzButtonModule, DataListComponent, TranslatePipe]
})
export class CollectionCodeComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly ptpAmountTpl = viewChild.required<TemplateRef<NzSafeAny>>('ptpAmountTpl');
  readonly caseTypeTpl = viewChild.required<TemplateRef<NzSafeAny>>('caseTypeTpl');

  tableConfig!: AntTableConfig;
  dataList: CollectionCodeDetail[] = [];

  private readonly dataService = inject(CollectionCodeService);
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
        { title: '催收代码', field: 'collectionCodeId' },
        { title: '催收代码名称', field: 'collectionCodeNameI18N' },
        { title: '催收代码备注', field: 'collectionCodeCommentI18N' },
        { title: '是否具有承诺金额属性', tdTemplate: this.ptpAmountTpl(), width: 180 },
        { title: '所属案件类型', tdTemplate: this.caseTypeTpl(), width: 600, notNeedEllipsis: true },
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
          .openAdd(this.buildAddFormConfig())
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .add(formValue as CollectionCodeSaveRequest)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  view(collectionCodeId: string): void {
    this.dataService
      .detail(collectionCodeId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const config = getCollectionCodeViewFormConfig();
        this.formModalService
          .open({
            ...config,
            initialData: this.toFormData(detail),
            customButtons: [
              {
                text: this.i18n.translate('返回'),
                onClick: () => this.formModalService.getLastModalInstance()?.close()
              }
            ]
          })
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe();
      });
  }

  edit(collectionCodeId: string): void {
    this.dataService
      .preUpdate(collectionCodeId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.formModalService
          .openEdit(this.buildEditFormConfig(), this.toFormData(res.record) as Record<string, NzSafeAny>)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .update(formValue as CollectionCodeSaveRequest)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(collectionCodeId: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate(`确认删除催收代码 ${collectionCodeId}？`),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () =>
        this.dataService
          .remove({ collectionCodeId: [collectionCodeId] })
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }))
    });
  }

  caseTypeLabels(detail: CollectionCodeDetail): string {
    const labels: string[] = [];
    if (detail.blPhoneColl === 'Y') labels.push(this.i18n.translate('电话催收'));
    if (detail.blFieldColl === 'Y') labels.push(this.i18n.translate('实地催收'));
    if (detail.blOutsrColl === 'Y') labels.push(this.i18n.translate('外包'));
    if (detail.blLitigColl === 'Y') labels.push(this.i18n.translate('诉讼'));
    if (detail.blRepossCol === 'Y') labels.push(this.i18n.translate('车辆处置'));
    if (detail.blInfRepair === 'Y') labels.push(this.i18n.translate('信息修复'));
    if (detail.blOtherBowl === 'Y') labels.push(this.i18n.translate('其他'));
    if (detail.blPreWrtoff === 'Y') labels.push(this.i18n.translate('待核销'));
    return labels.join(' / ');
  }

  flagLabel(value: NzSafeAny): string {
    return this.i18n.translate(this.normalizeFlag(value, 'N') === 'Y' ? '是' : '否');
  }

  private buildAddFormConfig(): FormModalConfig {
    const config = getCollectionCodeAddFormConfig();
    return {
      ...config,
      beforeSubmit: formValue => this.toRequest(formValue)
    };
  }

  private buildEditFormConfig(): FormModalConfig {
    const config = getCollectionCodeEditFormConfig();
    return {
      ...config,
      beforeSubmit: formValue => this.toRequest(formValue)
    };
  }

  private toRequest(formValue: Record<string, NzSafeAny>): CollectionCodeSaveRequest {
    const selectedFlags = new Set<string>((formValue['caseTypeFlags'] as string[] | undefined) || []);
    const normalizeText = (value: NzSafeAny): string => String(value ?? '').trim();

    return {
      collectionCodeId: normalizeText(formValue['collectionCodeId']),
      collectionCodeName: normalizeText(formValue['collectionCodeName']),
      collectionCodeComment: normalizeText(formValue['collectionCodeComment']),
      isEffectable: this.normalizeFlag(formValue['isEffectable'], 'Y'),
      isPtpAmount: this.normalizeFlag(formValue['isPtpAmount'], 'N'),
      appointmentDay: Number(formValue['appointmentDay'] ?? 0),
      blPhoneColl: selectedFlags.has('blPhoneColl') ? 'Y' : 'N',
      blFieldColl: selectedFlags.has('blFieldColl') ? 'Y' : 'N',
      blOutsrColl: selectedFlags.has('blOutsrColl') ? 'Y' : 'N',
      blLitigColl: selectedFlags.has('blLitigColl') ? 'Y' : 'N',
      blPreWrtoff: selectedFlags.has('blPreWrtoff') ? 'Y' : 'N',
      blOtherBowl: selectedFlags.has('blOtherBowl') ? 'Y' : 'N',
      blRepossCol: selectedFlags.has('blRepossCol') ? 'Y' : 'N',
      blInfRepair: selectedFlags.has('blInfRepair') ? 'Y' : 'N'
    };
  }

  private toFormData(detail: CollectionCodeDetail): Record<string, NzSafeAny> {
    return {
      ...detail,
      caseTypeFlags: COLLECTION_CASE_TYPE_FIELDS.filter(field => detail[field as keyof CollectionCodeDetail] === 'Y')
    };
  }

  private normalizeFlag(value: NzSafeAny, fallback: 'Y' | 'N'): 'Y' | 'N' {
    const normalized = String(value ?? '').trim().toUpperCase();
    return normalized === 'Y' || normalized === 'N' ? normalized : fallback;
  }
}
