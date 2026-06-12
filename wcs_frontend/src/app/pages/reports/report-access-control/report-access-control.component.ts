import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@app/core/services/common/i18n.service';
import { ReportAccessControl, ReportAccessControlDetail, ReportAccessControlService } from '@app/pages/reports/report-access-control/report-access-control.service';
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

import { getReportAccessControlAddFormConfig, getReportAccessControlEditFormConfig, getReportAccessControlViewFormConfig } from './report-access-control-form.config';

@Component({
  selector: 'app-report-access-control',
  templateUrl: './report-access-control.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class ReportAccessControlComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  tableConfig!: AntTableConfig;
  queryFormConfig!: QueryFormConfig;
  dataList: ReportAccessControl[] = [];
  searchParam: Partial<Pick<ReportAccessControl, 'roleId' | 'reportNumber'>> = {};

  roleOptions: Array<{ label: string; value: string }> = [];
  categoryOptions: Array<{ label: string; value: string }> = [];
  typeOptions: Array<{ label: string; value: string }> = [];
  reportOptions: Array<{ label: string; value: string }> = [];

  private service = inject(ReportAccessControlService);
  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);
  private formModalService = inject(FormModalService);
  private modalSrv = inject(NzModalService);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.getRoleReports();
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '角色', field: 'roleName' },
        { title: '报表大类', field: 'reportCategoryName' },
        { title: '报表类型', field: 'reportTypeName' },
        { title: '报表代码', field: 'reportName' },
        { title: '操作', tdTemplate: this.operationTpl() }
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
      collapsible: false,
      defaultCollapsed: false,
      fields: [
        { field: 'roleId', label: '角色', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'reportNumber', label: '报表代码', type: QueryFieldType.INPUT, placeholder: '请输入' }
      ]
    };
  }

  public getRoleReports(query?: NzTableQueryParams): void {
    this.tableConfig = { ...this.tableConfig, loading: true };
    const req: SearchCommonVO<NzSafeAny> = {
      pageSize: this.tableConfig.pageSize,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      filters: this.searchParam
    };

    this.service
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
    this.getRoleReports({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  reloadTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    this.getRoleReports({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleParamsChange(params: Partial<Pick<ReportAccessControl, 'roleId' | 'reportNumber'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: Partial<Pick<ReportAccessControl, 'roleId' | 'reportNumber'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.getRoleReports({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.getRoleReports({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  add(): void {
    this.service
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        this.setupOptions(preAdd);
        const config = getReportAccessControlAddFormConfig(this.roleOptions, this.categoryOptions, this.typeOptions, this.reportOptions);
        this.formModalService
          .openAdd(config)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.service
              .create(formValue as Omit<ReportAccessControl, 'roleReportId'>)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getRoleReports({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  view(roleReportId: number): void {
    this.service
      .getDetail(roleReportId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const cfg = getReportAccessControlViewFormConfig();
        cfg.initialData = { ...detail.roleReport } as Record<string, NzSafeAny>;
        this.formModalService.open(cfg).subscribe();
      });
  }

  edit(roleReportId: number): void {
    this.service
      .getDetail(roleReportId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        this.setupOptions(detail);
        const config = getReportAccessControlEditFormConfig(this.roleOptions, this.categoryOptions, this.typeOptions, this.reportOptions);
        const initialData: Record<string, NzSafeAny> = { ...detail.roleReport };
        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            const payload = { ...(formValue as ReportAccessControl), roleReportId };
            this.service
              .update(payload)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getRoleReports({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(roleReportId: number): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除报表权限 {roleReportId}？', { roleReportId }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.service
          .delete(roleReportId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getRoleReports({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  private setupOptions(data: ReportAccessControlDetail): void {
    this.roleOptions = (data.roleList || []).map(item => ({ label: item.label, value: item.value }));
    this.categoryOptions = (data.reportCategoryList || []).map(item => ({ label: item.label, value: item.value }));
    this.typeOptions = (data.reportTypeList || []).map(item => ({ label: item.label, value: item.value }));
    this.reportOptions = (data.reportList || []).map(item => ({ label: item.label, value: item.value }));
  }
}
