import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { SearchCommonVO } from '@core/services/types';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getModelTypeAddFormConfig, getModelTypeEditFormConfig, getModelTypeViewFormConfig } from './model-type-form';
import { SystemModelType, SystemModelTypeService } from './model-type.service';

type ModelTypeSearch = Partial<Pick<SystemModelType, 'modelTypeId' | 'modeltypeName'>>;

@Component({
  selector: 'app-model-type',
  templateUrl: './model-type.component.html',
  styleUrls: ['./model-type.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class ModelTypeComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  queryFormConfig!: QueryFormConfig;
  searchParam: ModelTypeSearch = {};
  tableConfig!: AntTableConfig;
  dataList: Array<SystemModelType & { id: string }> = [];

  private destroyRef = inject(DestroyRef);
  private modelTypeService = inject(SystemModelTypeService);
  private formModalService = inject(FormModalService);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);
  private modalSrv = inject(NzModalService);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleParamsChange(params: ModelTypeSearch): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: ModelTypeSearch): void {
    this.searchParam = { ...this.searchParam, ...params };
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
    this.message.info(this.i18n.translate('common.message.refreshSuccess'));
    this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  getDataList(query?: NzTableQueryParams): void {
    this.tableConfig = { ...this.tableConfig, loading: true };
    const req: SearchCommonVO<ModelTypeSearch> = {
      pageSize: this.tableConfig.pageSize,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      filters: this.searchParam
    };

    this.modelTypeService
      .query(req)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(page => {
        this.dataList = (page.list || []).map(r => ({ ...r, id: r.modelTypeId }));
        this.tableConfig = { ...this.tableConfig, total: page.total, pageIndex: page.pageIndex };
        this.cdr.detectChanges();
      });
  }

  add(): void {
    const config = getModelTypeAddFormConfig();
    this.formModalService
      .openAdd(config)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(formValue => {
        if (!formValue) {
          return;
        }
        this.modelTypeService
          .create(formValue)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      });
  }

  view(modelTypeId: string): void {
    this.modelTypeService
      .getDetail(modelTypeId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const cfg = getModelTypeViewFormConfig();
        cfg.initialData = { ...detail } as Record<string, NzSafeAny>;
        this.formModalService.open(cfg).subscribe();
      });
  }

  edit(modelTypeId: string): void {
    this.modelTypeService
      .getDetail(modelTypeId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const config = getModelTypeEditFormConfig();
        const initialData: Record<string, NzSafeAny> = { ...detail };
        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.modelTypeService
              .update(modelTypeId, formValue)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(modelTypeId: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('systemAdmin.modelType.confirm.deleteTitle'),
      nzContent: this.i18n.translate('systemAdmin.modelType.confirm.deleteContent', { modelTypeId }),
      nzOkText: this.i18n.translate('common.button.confirm'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('common.button.cancel'),
      nzOnOk: () => {
        this.modelTypeService
          .delete(modelTypeId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: false,
      defaultCollapsed: false,
      fields: [
        { field: 'modelTypeId', label: 'systemAdmin.modelType.field.modelTypeId', type: QueryFieldType.INPUT, placeholder: 'common.placeholder.input' },
        { field: 'modeltypeName', label: 'systemAdmin.modelType.field.modeltypeName', type: QueryFieldType.INPUT, placeholder: 'common.placeholder.input' }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: 'systemAdmin.modelType.table.modelTypeId', field: 'modelTypeId' },
        { title: 'systemAdmin.modelType.table.modeltypeName', field: 'modeltypeName' },
        { title: 'systemAdmin.modelType.table.modeltypeNameEn', field: 'modeltypeNameEn' },
        { title: 'systemAdmin.modelType.table.isvalid', field: 'isvalid' },
        { title: 'systemAdmin.modelType.table.icon', field: 'icon' },
        { title: 'systemAdmin.modelType.table.sort', field: 'sort' },
        { title: 'common.table.operation', tdTemplate: this.operationTpl(), width: 200 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }
}
