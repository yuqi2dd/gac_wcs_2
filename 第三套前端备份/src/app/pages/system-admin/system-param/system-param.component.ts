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
import { FormSelectOption } from '@shared/components/form-modal/form-modal.types';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFormConfig, QueryFieldType, SelectOption } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getSystemParamAddFormConfig, getSystemParamEditFormConfig, getSystemParamViewFormConfig } from './system-param-form';
import { SystemParam, SystemParamService } from './system-param.service';

type SystemParamSearch = Partial<Pick<SystemParam, 'paramName' | 'paramValue' | 'isvalid'>>;

@Component({
  selector: 'app-system-param',
  templateUrl: './system-param.component.html',
  styleUrls: ['./system-param.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class SystemParamComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  queryFormConfig!: QueryFormConfig;
  searchParam: SystemParamSearch = {};
  tableConfig!: AntTableConfig;
  dataList: Array<SystemParam & { id: string }> = [];

  private orgOptions: SelectOption[] = [];
  private taskTypeOptions: SelectOption[] = [];
  private yesNoOptions: SelectOption[] = [];

  private destroyRef = inject(DestroyRef);
  private systemParamService = inject(SystemParamService);
  private formModalService = inject(FormModalService);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);
  private modalSrv = inject(NzModalService);

  ngOnInit(): void {
    this.initTable();
    this.loadOptionsAndInit();
  }

  handleParamsChange(params: SystemParamSearch): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: SystemParamSearch): void {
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
    const req: SearchCommonVO<SystemParamSearch> = {
      pageSize: this.tableConfig.pageSize,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      filters: this.searchParam
    };

    this.systemParamService
      .query(req)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(page => {
        this.dataList = (page.list || []).map(r => ({ ...r, id: this.buildId(r.orgId, r.taskTypeId, r.paramName) }));
        this.tableConfig = { ...this.tableConfig, total: page.total, pageIndex: page.pageIndex };
        this.cdr.detectChanges();
      });
  }

  view(orgId: string, taskTypeId: string, paramName: string): void {
    this.systemParamService
      .getDetail(orgId, taskTypeId, paramName)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const cfg = getSystemParamViewFormConfig(this.toFormOptions(this.orgOptions), this.toFormOptions(this.taskTypeOptions), this.toFormOptions(this.yesNoOptions));
        cfg.initialData = { ...detail } as Record<string, NzSafeAny>;
        this.formModalService.open(cfg).subscribe();
      });
  }

  edit(orgId: string, taskTypeId: string, paramName: string): void {
    this.systemParamService
      .getDetail(orgId, taskTypeId, paramName)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const config = getSystemParamEditFormConfig(this.toFormOptions(this.orgOptions), this.toFormOptions(this.taskTypeOptions), this.toFormOptions(this.yesNoOptions));
        const initialData: Record<string, NzSafeAny> = { ...detail };
        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.systemParamService
              .update(orgId, taskTypeId, paramName, formValue)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(orgId: string, taskTypeId: string, paramName: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除系统参数 {orgId}/{taskTypeId}/{paramName}？', { orgId, taskTypeId, paramName }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.systemParamService
          .delete(orgId, taskTypeId, paramName)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  add(): void {
    const config = getSystemParamAddFormConfig(this.toFormOptions(this.orgOptions), this.toFormOptions(this.taskTypeOptions), this.toFormOptions(this.yesNoOptions));
    this.formModalService
      .openAdd(config)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(formValue => {
        if (!formValue) {
          return;
        }
        this.systemParamService
          .create(formValue)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      });
  }

  private loadOptionsAndInit(): void {
    this.systemParamService
      .options()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.orgOptions = (res.orgForParam || []).map(item => ({ label: item.label, value: item.value }));
        this.taskTypeOptions = (res.taskTypeForParam || []).map(item => ({ label: item.label, value: item.value }));
        this.yesNoOptions = (res.yesOrNo || []).map(item => ({ label: item.label, value: item.value }));
        this.initQueryForm();
        this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
      });
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      defaultCollapsed: true,
      fields: [
        { field: 'paramName', label: '参数名称', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'paramValue', label: '参数值', type: QueryFieldType.INPUT, placeholder: '请输入' },
        {
          field: 'isvalid',
          label: '有效标志',
          type: QueryFieldType.SELECT,
          placeholder: '请选择',
          options: this.yesNoOptions,
          allowClear: true
        }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '机构代码', field: 'orgId' },
        { title: '任务队列', field: 'taskTypeId' },
        { title: '参数名称', field: 'paramName' },
        { title: '参数值', field: 'paramValue' },
        { title: '参数描述', field: 'paramDescI18N' },
        { title: '有效标志', field: 'isvalid' },
        { title: '更新日期', field: 'updateDate' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 200 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  private toFormOptions(options: SelectOption[]): FormSelectOption[] {
    return (options || []).map(item => ({ label: item.label, value: item.value }));
  }

  private buildId(orgId: string, taskTypeId: string, paramName: string): string {
    return `${orgId}|${taskTypeId}|${paramName}`;
  }
}
