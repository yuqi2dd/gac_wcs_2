import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@app/core/services/common/i18n.service';
import { ReportDefine, ReportDefineService, ReportTypeOption } from '@app/pages/reports/report-define/report-define.service';
import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { FormModalService } from '@app/shared/components/form-modal/form-modal.service';
import { QueryFormComponent } from '@app/shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@app/shared/components/query-form/query-form.types';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { SearchCommonVO } from '@core/services/types';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getReportDefineAddFormConfig, getReportDefineEditFormConfig, getReportDefineViewFormConfig } from './report-define-form.config';

@Component({
  selector: 'app-report-define',
  templateUrl: './report-define.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class ReportDefineComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly isSuccessTpl = viewChild.required<TemplateRef<NzSafeAny>>('isSuccessTpl');

  tableConfig!: AntTableConfig;
  queryFormConfig!: QueryFormConfig;
  dataList: ReportDefine[] = [];
  searchParam: Partial<Pick<ReportDefine, 'reportNumber' | 'reportName' | 'reportCategoryId' | 'reportTypeId'>> = {};
  reportCategoryOptions: Array<{ label: string; value: string }> = [];
  reportTypeOptions: Array<{ label: string; value: string }> = [];
  private reportTypeList: ReportTypeOption[] = [];

  private reportDefineService = inject(ReportDefineService);
  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);
  private formModalService = inject(FormModalService);
  private modalSrv = inject(NzModalService);

  private showOperationError(err?: unknown): void {
    const raw = (err as { message?: string } | undefined)?.message;
    if (raw) {
      this.message.error(raw);
      return;
    }
    this.message.error(this.i18n.translate('操作失败'));
  }

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.loadLookupOptions();
    this.getReportDefines();
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '报表代码', field: 'reportNumber' },
        { title: '报表大类', field: 'reportCategoryName' },
        { title: '报表类型', field: 'reportTypeName' },
        { title: '报表名称', field: 'reportName' },
        { title: '报表周期', field: 'reportPeriod' },
        { title: 'SQL键值', field: 'sqlKey' },
        { title: '是否导出成功', field: 'isSuccess', tdTemplate: this.isSuccessTpl() },
        { title: '操作', tdTemplate: this.operationTpl(), width: 200 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        { field: 'reportNumber', label: '报表代码', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'reportName', label: '报表名称', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'reportCategoryId', label: '报表大类', type: QueryFieldType.SELECT, options: this.reportCategoryOptions },
        { field: 'reportTypeId', label: '报表类型', type: QueryFieldType.SELECT, options: this.reportTypeOptions }
      ]
    };
  }

  private loadLookupOptions(): void {
    this.reportDefineService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        this.reportCategoryOptions = (preAdd.reportCategoryList || []).map(category => ({ label: category.reportTypeName, value: category.reportTypeId }));
        this.reportTypeList = preAdd.reportTypeList || [];
        this.reportTypeOptions = this.getReportTypeOptions();
        this.updateQueryFormOptions();
        this.cdr.detectChanges();
      });
  }

  private updateQueryFormOptions(): void {
    if (!this.queryFormConfig?.fields?.length) {
      return;
    }
    const fields = this.queryFormConfig.fields.map(field => {
      if (field.field === 'reportCategoryId') {
        return { ...field, options: this.reportCategoryOptions };
      }
      if (field.field === 'reportTypeId') {
        return { ...field, options: this.reportTypeOptions };
      }
      return field;
    });
    this.queryFormConfig = { ...this.queryFormConfig, fields };
  }

  private getReportTypeOptions(reportCategoryId?: string): Array<{ label: string; value: string }> {
    const filtered = reportCategoryId
      ? this.reportTypeList.filter(type => type.reportCategoryId === reportCategoryId)
      : this.reportTypeList;
    return filtered.map(type => ({ label: type.reportTypeName, value: type.reportTypeId }));
  }

  public getReportDefines(query?: NzTableQueryParams): void {
    this.tableConfig = { ...this.tableConfig, loading: true };
    const req: SearchCommonVO<NzSafeAny> = {
      pageSize: this.tableConfig.pageSize,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      filters: this.searchParam
    };

    this.reportDefineService
      .query(req)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(page => {
        this.dataList = page.list || [];
        this.tableConfig = { ...this.tableConfig, total: page.total, pageIndex: page.pageIndex };
        this.cdr.detectChanges();
      });
  }

  changePageSize(size: number): void {
    this.tableConfig = { ...this.tableConfig, pageSize: size, pageIndex: 1 };
    this.getReportDefines({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  reloadTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    this.getReportDefines({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleParamsChange(params: Partial<Pick<ReportDefine, 'reportNumber' | 'reportName' | 'reportCategoryId' | 'reportTypeId'>>): void {
    const nextParams = { ...this.searchParam, ...params };
    if (params.reportCategoryId !== undefined) {
      this.reportTypeOptions = this.getReportTypeOptions(params.reportCategoryId || undefined);
      if (nextParams.reportTypeId && !this.reportTypeOptions.some(option => option.value === nextParams.reportTypeId)) {
        nextParams.reportTypeId = undefined;
      }
      this.updateQueryFormOptions();
    }
    this.searchParam = nextParams;
    this.cdr.detectChanges();
  }

  handleSearch(params: Partial<Pick<ReportDefine, 'reportNumber' | 'reportName' | 'reportCategoryId' | 'reportTypeId'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.getReportDefines({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.reportTypeOptions = this.getReportTypeOptions();
    this.updateQueryFormOptions();
    this.getReportDefines({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  add(): void {
    this.reportDefineService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        this.reportCategoryOptions = (preAdd.reportCategoryList || []).map(category => ({ label: category.reportTypeName, value: category.reportTypeId }));
        this.reportTypeList = preAdd.reportTypeList || [];
        const defaultCategoryId = this.reportCategoryOptions[0]?.value as string | undefined;
        const initialReportTypeOptions = this.getReportTypeOptions(defaultCategoryId);
        const config = getReportDefineAddFormConfig(this.reportCategoryOptions, initialReportTypeOptions, (value, form) => {
          const nextOptions = this.getReportTypeOptions(value);
          const targetField = config.fields.find(field => field.field === 'reportTypeId');
          if (targetField) {
            targetField.selectOptions = nextOptions;
          }
          form?.get('reportTypeId')?.setValue(nextOptions[0]?.value ?? '');
        });
        config.fields = config.fields.map(field => {
          if (field.field === 'reportCategoryId') {
            return { ...field, initialValue: defaultCategoryId };
          }
          if (field.field === 'reportTypeId') {
            return { ...field, selectOptions: initialReportTypeOptions, initialValue: initialReportTypeOptions[0]?.value ?? '' };
          }
          return field;
        });
        this.formModalService
          .openAdd(config)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.reportDefineService
              .create(formValue as ReportDefine)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe({
                next: () => this.getReportDefines({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }),
                error: err => this.showOperationError(err)
              });
          });
      });
  }

  view(reportNumber: string): void {
    this.reportDefineService
      .getDetail(reportNumber)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        this.reportCategoryOptions = (detail.reportCategoryList || []).map(category => ({ label: category.reportTypeName, value: category.reportTypeId }));
        this.reportTypeList = detail.reportTypeList || [];
        const initialReportTypeOptions = this.getReportTypeOptions(detail.reportDefine?.reportCategoryId);
        const cfg = getReportDefineViewFormConfig(this.reportCategoryOptions, initialReportTypeOptions);
        cfg.initialData = { ...detail.reportDefine } as Record<string, NzSafeAny>;
        this.formModalService.open(cfg).subscribe();
      });
  }

  edit(reportNumber: string): void {
    this.reportDefineService
      .getDetail(reportNumber)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        this.reportCategoryOptions = (detail.reportCategoryList || []).map(category => ({ label: category.reportTypeName, value: category.reportTypeId }));
        this.reportTypeList = detail.reportTypeList || [];
        const initialReportTypeOptions = this.getReportTypeOptions(detail.reportDefine?.reportCategoryId);
        const config = getReportDefineEditFormConfig(this.reportCategoryOptions, initialReportTypeOptions, (value, form) => {
          const nextOptions = this.getReportTypeOptions(value);
          const targetField = config.fields.find(field => field.field === 'reportTypeId');
          if (targetField) {
            targetField.selectOptions = nextOptions;
          }
          form?.get('reportTypeId')?.setValue(nextOptions[0]?.value ?? '');
        });
        const initialData: Record<string, NzSafeAny> = { ...detail.reportDefine };
        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            const payload = { ...(formValue as ReportDefine), reportNumber };
            this.reportDefineService
              .update(payload)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getReportDefines({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(reportNumber: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除报表代码为 {reportNumber} 的记录？', { reportNumber }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.reportDefineService
          .delete(reportNumber)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getReportDefines({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }
}
