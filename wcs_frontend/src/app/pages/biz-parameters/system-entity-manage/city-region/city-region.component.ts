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

import { CityRegionDetail, CityRegionSaveRequest, CityRegionService } from './city-region.service';

@Component({
  selector: 'app-city-region',
  templateUrl: './city-region.component.html',
  styleUrls: ['./city-region.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [CommonModule, NzButtonModule, DataListComponent, TranslatePipe]
})
export class CityRegionComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  tableConfig!: AntTableConfig;
  dataList: CityRegionDetail[] = [];

  private readonly dataService = inject(CityRegionService);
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
        { title: '区域代码', field: 'regionCode' },
        { title: '区域名称', field: 'regionName' },
        { title: '区域描述', field: 'regionDescription' },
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
              .add(formValue as CityRegionSaveRequest)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  view(regionCode: string): void {
    this.dataService
      .detail(regionCode)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        this.formModalService.open(this.getViewFormConfig(detail)).pipe(takeUntilDestroyed(this.destroyRef)).subscribe();
      });
  }

  edit(regionCode: string): void {
    this.dataService
      .preUpdate(regionCode)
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
              .update(formValue as CityRegionSaveRequest)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(regionCode: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确定删除该区域吗？'),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () =>
        this.dataService
          .remove({ regionCode: [regionCode] })
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }))
    });
  }

  private getAddFormConfig(): FormModalConfig {
    return {
      title: '新增区域',
      width: 560,
      submitText: '保存',
      fields: [
        { field: 'regionCode', label: '区域代码', type: FormFieldType.INPUT, required: true },
        { field: 'regionName', label: '区域名称', type: FormFieldType.INPUT, required: true },
        { field: 'regionDescription', label: '区域描述', type: FormFieldType.TEXTAREA, required: false },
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
      title: '编辑区域',
      fields: this.getAddFormConfig().fields.map(field => (field.field === 'regionCode' ? { ...field, disabled: true } : field))
    };
  }

  private getViewFormConfig(detail: CityRegionDetail): FormModalConfig {
    return {
      ...this.getEditFormConfig(),
      title: '区域详情',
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
