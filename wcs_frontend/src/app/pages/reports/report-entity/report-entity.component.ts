import { CommonModule } from '@angular/common';
import { Component, OnInit, ChangeDetectionStrategy, inject, ChangeDetectorRef, DestroyRef, viewChild, TemplateRef, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@app/core/services/common/i18n.service';
import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { FormModalService } from '@app/shared/components/form-modal/form-modal.service';
import { QueryFormComponent } from '@app/shared/components/query-form/query-form.component';
import { QueryFormConfig, QueryFieldType } from '@app/shared/components/query-form/query-form.types';
import { ReportPeriodPipe } from '@app/shared/pipes/report-period.pipe';
import { ReportTypePipe } from '@app/shared/pipes/report-type.pipe';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { YnPipe } from '@app/shared/pipes/yn.pipe';
import { SearchCommonVO } from '@core/services/types';
import { ReportEntity, ReportEntityService } from '@services/reports/report-entity.service';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getReportEntityAddFormConfig, getReportEntityEditFormConfig, getReportEntityViewFormConfig } from './report-entity-form.config';

@Component({
  selector: 'app-report-entity',
  templateUrl: './report-entity.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe, YnPipe, ReportTypePipe, ReportPeriodPipe]
})
export class ReportEntityComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly isSuccessTpl = viewChild.required<TemplateRef<NzSafeAny>>('isSuccessCell');
  readonly reportTypeTpl = viewChild.required<TemplateRef<NzSafeAny>>('reportTypeCell');
  readonly reportPeriodTpl = viewChild.required<TemplateRef<NzSafeAny>>('reportPeriodCell');
  tableConfig!: AntTableConfig;
  dataList: ReportEntity[] = [];
  searchParam: Partial<Pick<ReportEntity, 'reportNumber' | 'reportName'>> = {};
  queryFormConfig!: QueryFormConfig;
  reportTypeNames: any[] = [];
  reportPeriodNames: any[] = [];
  reportTypes = signal<any[]>([]);
  reportPeriods = signal<any[]>([]);
  private reportEntityService = inject(ReportEntityService);
  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);
  private formModalService = inject(FormModalService);
  private modalSrv = inject(NzModalService);
  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.getReportEntiies();
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '报表代码', field: 'reportNumber' },
        { title: '报表类型ID', field: 'reportTypeId', tdTemplate: this.reportTypeTpl() },
        { title: '报表名称', field: 'reportName' },
        { title: '报表频率', field: 'reportPeriod', tdTemplate: this.reportPeriodTpl() },
        { title: '模板名称', field: 'rpTemplateName' },
        { title: '是否导出成功', field: 'isSuccess', tdTemplate: this.isSuccessTpl() },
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
        { field: 'reportNumber', label: '报表代码', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'reportName', label: '报表名称', type: QueryFieldType.INPUT, placeholder: '请输入' }
      ]
    };
  }

  public getReportEntiies(query?: NzTableQueryParams): void {
    this.tableConfig = { ...this.tableConfig, loading: true };
    const req: SearchCommonVO<NzSafeAny> = {
      pageSize: this.tableConfig.pageSize,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      filters: this.searchParam
    };
    this.reportEntityService
      .getReportEntity(req)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(entity => {
        this.reportTypeNames = [];
        this.reportPeriodNames = [];
        this.dataList = [];

        entity.list.forEach(data => {
          this.dataList.push(data.report);
        });
        entity.list[0].reportTypeList.forEach(type => {
          this.reportTypeNames.push({ label: type.reportTypeName, value: type.reportTypeId });
        });
        entity.list[0].reportPeriodList.forEach(type => {
          this.reportPeriodNames.push({ label: type.reportTypeName, value: type.reportTypeId });
        });
        this.reportTypes.set(entity.list[0].reportTypeList);
        this.reportPeriods.set(entity.list[0].reportPeriodList);

        // this.dataList = (entity.list || []);
        this.tableConfig = { ...this.tableConfig, total: entity.total, pageIndex: entity.pageIndex };
        this.cdr.detectChanges();
      });
  }
  changePageSize(size: number): void {
    this.tableConfig = { ...this.tableConfig, pageSize: size, pageIndex: 1 };
    this.getReportEntiies({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  reloadTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    this.getReportEntiies({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleParamsChange(params: Partial<Pick<ReportEntity, 'reportNumber' | 'reportName'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: Partial<Pick<ReportEntity, 'reportNumber' | 'reportName'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.getReportEntiies({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.getReportEntiies({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  add(): void {
    this.reportEntityService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        this.reportTypeNames = [];
        this.reportPeriodNames = [];
        preAdd.reportTypeList.forEach(type => {
          this.reportTypeNames.push({ label: type.reportTypeName, value: type.reportTypeId });
        });
        preAdd.reportPeriodList.forEach(type => {
          this.reportPeriodNames.push({ label: type.reportTypeName, value: type.reportTypeId });
        });
        const config = getReportEntityAddFormConfig(this.reportTypeNames, this.reportPeriodNames);
        this.formModalService
          .openAdd(config)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.reportEntityService
              .create(formValue)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getReportEntiies({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  view(reportNumber: string): void {
    this.reportEntityService
      .getDetail(reportNumber)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const cfg = getReportEntityViewFormConfig();
        cfg.initialData = { ...detail.report } as Record<string, NzSafeAny>;
        this.formModalService.open(cfg).subscribe();
      });
  }

  edit(reportNumber: string): void {
    this.reportEntityService
      .getDetail(reportNumber)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        this.reportTypeNames = [];
        this.reportPeriodNames = [];
        detail.reportTypeList.forEach(type => {
          this.reportTypeNames.push({ label: type.reportTypeName, value: type.reportTypeId });
        });
        detail.reportPeriodList.forEach(type => {
          this.reportPeriodNames.push({ label: type.reportTypeName, value: type.reportTypeId });
        });
        const config = getReportEntityEditFormConfig(this.reportTypeNames, this.reportPeriodNames);
        const initialData: Record<string, NzSafeAny> = { ...detail.report };
        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.reportEntityService
              .update(formValue)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getReportEntiies({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(reportNumber: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除实体 {ReportNumber} 吗？', { reportNumber }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.reportEntityService
          .delete(reportNumber)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getReportEntiies({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }
}
