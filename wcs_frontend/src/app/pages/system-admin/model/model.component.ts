import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { ModelTypeOption, SystemModelTypeService } from '@app/pages/system-admin/model-type/model-type.service';
import { SystemModel, SystemModelService } from '@app/pages/system-admin/model/model.service';
import { I18nService } from '@core/services/common/i18n.service';
import { SearchCommonVO } from '@core/services/types';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { FormSelectOption } from '@shared/components/form-modal/form-modal.types';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFormConfig, QueryFieldType } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getModelAddFormConfig, getModelEditFormConfig, getModelViewFormConfig } from './model-form';

type ModelSearch = Partial<Pick<SystemModel, 'modelId' | 'modelName'>>;

@Component({
  selector: 'app-model',
  templateUrl: './model.component.html',
  styleUrls: ['./model.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class ModelComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  queryFormConfig!: QueryFormConfig;
  searchParam: ModelSearch = {};
  tableConfig!: AntTableConfig;
  dataList: Array<SystemModel & { id: string }> = [];

  private destroyRef = inject(DestroyRef);
  private modelService = inject(SystemModelService);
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

  handleParamsChange(params: ModelSearch): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: ModelSearch): void {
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
    this.message.info(this.i18n.translate('刷新成功'));
    this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  getDataList(query?: NzTableQueryParams): void {
    this.tableConfig = { ...this.tableConfig, loading: true };
    const req: SearchCommonVO<ModelSearch> = {
      pageSize: this.tableConfig.pageSize,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      filters: this.searchParam
    };

    this.modelService
      .query(req)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(page => {
        this.dataList = (page.list || []).map(r => ({ ...r, id: r.modelId }));
        this.tableConfig = { ...this.tableConfig, total: page.total, pageIndex: page.pageIndex };
        this.cdr.detectChanges();
      });
  }

  view(modelId: string): void {
    forkJoin({
      detail: this.modelService.getDetail(modelId),
      modelTypes: this.modelTypeService.getOptions()
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(({ detail, modelTypes }) => {
        const cfg = getModelViewFormConfig(this.mapModelTypeOptions(modelTypes));
        cfg.initialData = { ...detail } as Record<string, NzSafeAny>;
        this.formModalService.open(cfg).subscribe();
      });
  }

  edit(modelId: string): void {
    forkJoin({
      detail: this.modelService.getDetail(modelId),
      modelTypes: this.modelTypeService.getOptions()
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(({ detail, modelTypes }) => {
        const config = getModelEditFormConfig(this.mapModelTypeOptions(modelTypes));
        const initialData: Record<string, NzSafeAny> = { ...detail };
        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.modelService
              .update(modelId, formValue)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(modelId: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除模块 {modelId}？', { modelId }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.modelService
          .delete(modelId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  add(): void {
    this.modelTypeService
      .getOptions()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(modelTypes => {
        const config = getModelAddFormConfig(this.mapModelTypeOptions(modelTypes));
        this.formModalService
          .openAdd(config)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.modelService
              .create(formValue)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  private mapModelTypeOptions(options: ModelTypeOption[]): FormSelectOption[] {
    return options.map(item => ({
      label: item.modeltypeNameI18N || item.modeltypeName || item.modeltypeNameEn || item.modelTypeId,
      value: item.modelTypeId
    }));
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: false,
      defaultCollapsed: false,
      fields: [
        { field: 'modelId', label: '模块ID', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'modelName', label: '模块名称', type: QueryFieldType.INPUT, placeholder: '请输入' }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '模块ID', field: 'modelId' },
        { title: '模块名称', field: 'modelName' },
        { title: '模块名称(英)', field: 'modelNameEng' },
        { title: '模块类型名称', field: 'modelTypeNameI18N' },
        { title: '模块URL', field: 'modelUrl' },
        { title: '模块KEY', field: 'modelKey' },
        { title: '图标', field: 'icon' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 200 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }
}
