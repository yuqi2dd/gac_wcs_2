import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, OnInit, DestroyRef, AfterViewInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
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

import { CityRegionService, CityRegionDetail, CityRegionAddRequest, CityRegionUpdateRequest, CityRegionDeleteRequest } from './city-region.service';
import { R } from 'node_modules/msw/lib/core/HttpResponse-U6SfxBlj.mjs';

@Component({
  selector: 'app-city-region',
  templateUrl: './city-region.component.html',
  styleUrls: ['./city-region.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [CommonModule, NzButtonModule, NzCardModule, NzIconModule, NzGridModule, NzDividerModule, NzModalModule, DataListComponent, TranslatePipe]
})
export class CityRegionComponent implements OnInit, AfterViewInit {
  _onReuseInit(): void {
    this.loadData();
  }

  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly tableBtns = viewChild.required<TemplateRef<NzSafeAny>>('tableBtns');

  loading = false;
  selectedRegionCode: string | null = null;

  currentTableConfig!: AntTableConfig;
  dataList: CityRegionDetail[] = [];

  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private modal = inject(NzModalService);
  private cityRegionService = inject(CityRegionService);
  private formModalService = inject(FormModalService);
  private i18n = inject(I18nService);
  private route = inject(ActivatedRoute);

  ngOnInit(): void {
    this.initTable();
    this.loadData();
  }

  ngAfterViewInit(): void {
    this.cdr.detectChanges();
  }

  private initTable(): void {
    this.currentTableConfig = {
      headers: [
        { title: '操作', width: 180, tdTemplate: this.operationTpl() },
        { title: '区域代码', field: 'regionCode', width: 120 },
        { title: '区域名称', field: 'regionName', width: 120 },
        { title: '区域描述', field: 'regionDescription' },
        { title: '是否有效', field: 'isActive', width: 100 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showPagination: false, // No pagination for this module
      loading: true
    };
  }

  // This is not used because pagination is disabled, but kept for consistency
  onQueryParamsChange(): void {
    //
  }

  loadData(): void {
    this.loading = true;
    this.currentTableConfig.loading = true;
    this.cityRegionService
      .query({})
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
        const req: CityRegionAddRequest = {
          regionCode: formValue.regionCode,
          regionName: formValue.regionName,
          regionDesc: formValue.regionDescription,
          regionNameEn: '', // Placeholder, as English fields are not in the form
          regionDescEn: null, // Placeholder
          isvalid: formValue.isActive
        };
        this.loading = true;
        this.cityRegionService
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

  view(regionCode: string): void {
    this.selectedRegionCode = regionCode;
    this.loading = true;
    this.cityRegionService
      .getDetail(regionCode)
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(detail => {
        const config = this.getViewFormConfig(regionCode);
        this.patchInitialValues(config, detail);
        this.formModalService.open(config).pipe(takeUntilDestroyed(this.destroyRef)).subscribe();
      });
  }

  edit(regionCode: string): void {
    this.selectedRegionCode = regionCode;
    this.loading = true;
    this.cityRegionService
      .getDetail(regionCode)
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(detail => {
        const config = this.getEditFormConfig(regionCode);
        this.patchInitialValues(config, detail);
        this.formModalService
          .open(config)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }

            const req = { ...formValue, regionCode } as CityRegionUpdateRequest;
            this.loading = true;
            this.cityRegionService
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

  deleteItem(regionCode: string): void {
    this.modal.confirm({
      nzTitle: this.i18n.translate('确定删除该区域吗？'),
      nzContent: '',
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        const req: CityRegionDeleteRequest = { regionCode: [regionCode] };
        this.loading = true;
        this.cityRegionService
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
          field: 'regionName',
          label: '区域名称',
          type: FormFieldType.INPUT,
          required: true
        },
        {
          field: 'regionDescription',
          label: '区域描述',
          type: FormFieldType.TEXTAREA,
          required: false
        },
        {
          field: 'isActive',
          label: '是否有效',
          type: FormFieldType.SELECT,
          required: true,
          selectOptions: [
            { label: 'Y', value: 'Y' },
            { label: 'N', value: 'N' }
          ]
        }
      ]
    };
  }

  private getAddFormConfig(): FormModalConfig {
    const config = this.getBaseFormConfig();
    config.title = '新增区域';
    // As per user, regionCode is user-input for all modules
    config.fields.unshift({
      field: 'regionCode',
      label: '区域代码',
      type: FormFieldType.INPUT,
      required: true
    });
    // Set default for isActive
    const isActiveField = config.fields.find(f => f.field === 'isActive');
    if (isActiveField) {
      isActiveField.initialValue = 'Y';
    }
    return config;
  }

  private getEditFormConfig(regionCode: string): FormModalConfig {
    const config = this.getBaseFormConfig();
    config.title = '编辑区域';
    config.fields.unshift({
      field: 'regionCode',
      label: '区域代码',
      type: FormFieldType.INPUT,
      required: true,
      disabled: true // PK is not editable
    });
    return config;
  }

  private getViewFormConfig(regionCode: string): FormModalConfig {
    const config = this.getEditFormConfig(regionCode);
    config.title = '区域详情';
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
          this.edit(regionCode);
        }
      }
    ];
    return config;
  }
}
