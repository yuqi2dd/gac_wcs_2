import { ReportCategory, ReportCategoryService } from '@app/core/services/http/reports/report-category.service';
import { Component, OnInit, ChangeDetectionStrategy, inject, ChangeDetectorRef, DestroyRef, viewChild, TemplateRef } from '@angular/core';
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
import { NzModalService } from 'ng-zorro-antd/modal';
import { FormModalService } from '@app/shared/components/form-modal/form-modal.service';
import { getReportCategoryAddFormConfig, getReportCategoryEditFormConfig, getReportCategoryViewFormConfig } from './report-category-form.config';


@Component({
  selector: 'app-report-category',
  templateUrl: './report-category.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    FormsModule,
    NzButtonModule,
    QueryFormComponent,
    DataListComponent,
    TranslatePipe
  ]
})

export class ReportCategoryComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  tableConfig!: AntTableConfig;
  dataList: Array<ReportCategory> = [];
  searchParam: Partial<Pick<ReportCategory, 'reportCategoryId' | 'reportCategoryName'>> = {};
  queryFormConfig!: QueryFormConfig;
  private reportCategoryService = inject(ReportCategoryService);
  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);
  private formModalService = inject(FormModalService);
  private modalSrv = inject(NzModalService);
    ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.getReportCategories();
  }
    private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '报表分类ID', field: 'reportCategoryId' },
        { title: '报表分类名称', field: 'reportCategoryName' },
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
        { field: 'reportCategoryId', label: '报表分类ID', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'reportCategoryName', label: '报表分类名称', type: QueryFieldType.INPUT, placeholder: '请输入' }
      ]
    };
  }

  public getReportCategories(query?: NzTableQueryParams): void{
      this.tableConfig = { ...this.tableConfig, loading: true };
      const req: SearchCommonVO<NzSafeAny> = {
      pageSize: this.tableConfig.pageSize,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      filters: this.searchParam
    };
    this.reportCategoryService.getReportCategory(req)
    .pipe(
          finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
      takeUntilDestroyed(this.destroyRef)
    )
    .subscribe(category => {
        this.dataList = (category.list || []);
        this.tableConfig = { ...this.tableConfig, total: category.total, pageIndex: category.pageIndex };
        this.cdr.detectChanges();
    })

  }
  changePageSize(size: number): void {
    this.tableConfig = { ...this.tableConfig, pageSize: size, pageIndex: 1 };
    this.getReportCategories({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  reloadTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    this.getReportCategories({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleParamsChange(params: Partial<Pick<ReportCategory, 'reportCategoryId' | 'reportCategoryName'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: Partial<Pick<ReportCategory, 'reportCategoryId' | 'reportCategoryName'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.getReportCategories({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.getReportCategories({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  add(): void {
    this.reportCategoryService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((preAdd) => {
          const config = getReportCategoryAddFormConfig();
          this.formModalService
            .openAdd(config)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe(formValue => {
              if (!formValue) {
                return;
              }
              this.reportCategoryService
                .create(formValue)
                .pipe(takeUntilDestroyed(this.destroyRef))
                .subscribe(() => this.getReportCategories({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
            });
      })

  }

    view(reportCategoryId: string): void {
      this.reportCategoryService
        .getDetail(reportCategoryId)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe(detail => {
          const cfg = getReportCategoryViewFormConfig();
          cfg.initialData = { ...detail.reportCategory } as Record<string, NzSafeAny>;
          this.formModalService.open(cfg).subscribe();
        });
    }

    edit(reportCategoryId: string): void {
      this.reportCategoryService
        .getDetail(reportCategoryId)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe(detail => {
          const config = getReportCategoryEditFormConfig();
          const initialData: Record<string, NzSafeAny> = { ...detail.reportCategory };
          this.formModalService
            .openEdit(config, initialData)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe(formValue => {
              if (!formValue) {
                return;
              }
              this.reportCategoryService
                .update(formValue)
                .pipe(takeUntilDestroyed(this.destroyRef))
                .subscribe(() => this.getReportCategories({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
            });
        });
    }

    delete(reportCategoryId: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除大类 {reportCategoryId} 吗？', { reportCategoryId }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.reportCategoryService
          .delete(reportCategoryId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getReportCategories({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }
}
