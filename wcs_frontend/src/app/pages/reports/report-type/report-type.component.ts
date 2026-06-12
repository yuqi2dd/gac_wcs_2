import { Component, OnInit, ChangeDetectionStrategy, inject, ChangeDetectorRef, DestroyRef, viewChild, TemplateRef, signal } from '@angular/core';
import { finalize } from 'rxjs/operators';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { SearchCommonVO } from '@core/services/types';
import { NzTableQueryParams } from 'ng-zorro-antd/table';
import { NzMessageService } from 'ng-zorro-antd/message';
import { I18nService } from '@app/core/services/common/i18n.service';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { QueryFormComponent } from '@app/shared/components/query-form/query-form.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { QueryFormConfig, QueryFieldType} from '@app/shared/components/query-form/query-form.types';
import { ReportType, ReportTypeService } from '@app/core/services/http/reports/report-type.service';
import { getReportTypeAddFormConfig, getReportTypeEditFormConfig, getReportTypeViewFormConfig } from './report-type-form.config';
import { FormModalService } from '@app/shared/components/form-modal/form-modal.service';
import { NzModalService } from 'ng-zorro-antd/modal';
import { YnPipe } from '@app/shared/pipes/yn.pipe';
import { ReportTypePipe } from '@app/shared/pipes/report-type.pipe';
import { reportCategoryList } from '../type-data';

@Component({
  selector: 'app-report-type',
  templateUrl: './report-type.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    FormsModule,
    NzButtonModule,
    QueryFormComponent,
    DataListComponent,
    TranslatePipe,
    YnPipe,
    ReportTypePipe
  ]
})

export class ReportTypeComponent implements OnInit {
    readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
    readonly isExportTpl = viewChild.required<TemplateRef<NzSafeAny>>('isExportCell');
    readonly reportTypeTpl = viewChild.required<TemplateRef<NzSafeAny>>('reportTypeCell');
    tableConfig!: AntTableConfig;
    dataList: Array<ReportType> = [];
    reportTypes = signal<any[]>([]);
    searchParam: Partial<Pick<ReportType, 'reportTypeName' | 'reportCategoryId'>> = {};
    queryFormConfig!: QueryFormConfig;
    private reportTypeService = inject(ReportTypeService);
    private destroyRef = inject(DestroyRef);
    private cdr = inject(ChangeDetectorRef);
    private message = inject(NzMessageService);
    private i18n = inject(I18nService);
    private formModalService = inject(FormModalService);
    private modalSrv = inject(NzModalService);
    ReportCategoryIDs: Array<any> = [];
    ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.getReportTypes();
  }

    private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '报表类型ID', field: 'reportTypeId' },
        { title: '报表类型名称', field: 'reportTypeName' },
        { title: '报表分类ID', field: 'reportCategoryId', tdTemplate: this.reportTypeTpl() },
        { title: '报表类型描述', field: 'reportTypeDesc' },
        { title: '是否导出', field: 'isExport', tdTemplate: this.isExportTpl() },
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
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        { field: 'reportTypeName', label: '报表类型名称', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'reportCategoryId', label: '报表分类ID', type: QueryFieldType.INPUT, placeholder: '请输入' }
      ]
    };
  }
    public getReportTypes(query?: NzTableQueryParams): void{
      this.tableConfig = { ...this.tableConfig, loading: true };
      const req: SearchCommonVO<NzSafeAny> = {
      pageSize: this.tableConfig.pageSize,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      filters: this.searchParam
    };
    this.reportTypeService.getReportType(req)
    .pipe(
          finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
      takeUntilDestroyed(this.destroyRef)
    )
    .subscribe(type => {
        this.ReportCategoryIDs = [];
        this.reportTypes.set(type.list[0].reportCategoryList);
        type.list[0].reportCategoryList.map(type=>{
          this.ReportCategoryIDs.push({label: type.reportTypeName, value: type.reportTypeId});
        });
        this.dataList = [];
        type.list.map(data=>{
          this.dataList.push(data.reportType);
        })
        // this.dataList = (type.list || []);
        this.tableConfig = { ...this.tableConfig, total: type.total, pageIndex: type.pageIndex };
        this.cdr.detectChanges();
    })

  }

  changePageSize(size: number): void {
    this.tableConfig = { ...this.tableConfig, pageSize: size, pageIndex: 1 };
    this.getReportTypes({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  reloadTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    this.getReportTypes({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleParamsChange(params: Partial<Pick<ReportType, 'reportTypeName' | 'reportCategoryId'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: Partial<Pick<ReportType, 'reportTypeName' | 'reportCategoryId'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.getReportTypes({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.getReportTypes({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  add(): void {
    this.reportTypeService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((preAdd) => {
          this.ReportCategoryIDs = [];
          preAdd.reportCategoryList.map(type=>{
            this.ReportCategoryIDs.push({label: type.reportTypeName, value: type.reportTypeId});
          });
          const config = getReportTypeAddFormConfig(this.ReportCategoryIDs);
          this.formModalService
            .openAdd(config)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe(formValue => {
              if (!formValue) {
                return;
              }
              this.reportTypeService
                .create(formValue)
                .pipe(takeUntilDestroyed(this.destroyRef))
                .subscribe(() => this.getReportTypes({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
            });
      })

  }

    view(reportTypeId: string): void {
      this.reportTypeService
        .getDetail(reportTypeId)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe(detail => {
          const cfg = getReportTypeViewFormConfig();
          cfg.initialData = { ...detail.reportType } as Record<string, NzSafeAny>;
          this.formModalService.open(cfg).subscribe();
        });
    }

    edit(reportTypeId: string): void {
      this.reportTypeService
        .getDetail(reportTypeId)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe(detail => {
           this.ReportCategoryIDs = [];
           detail.reportCategoryList.map(type=>{
            this.ReportCategoryIDs.push({label: type.reportTypeName, value: type.reportTypeId});
          });
          const config = getReportTypeEditFormConfig(this.ReportCategoryIDs);
          const initialData: Record<string, NzSafeAny> = { ...detail.reportType };
          this.formModalService
            .openEdit(config, initialData)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe(formValue => {
              if (!formValue) {
                return;
              }
              this.reportTypeService
                .update(formValue)
                .pipe(takeUntilDestroyed(this.destroyRef))
                .subscribe(() => this.getReportTypes({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
            });
        });
    }

    delete(reportTypeId: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除实体 {ReportNumber} 吗？', { reportTypeId }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.reportTypeService
          .delete(reportTypeId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getReportTypes({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }
}
