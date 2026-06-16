import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@app/core/services/common/i18n.service';
import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { FormModalService } from '@app/shared/components/form-modal/form-modal.service';
import { QueryFormComponent } from '@app/shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@app/shared/components/query-form/query-form.types';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getCaseTypeAddFormConfig, getCaseTypeEditFormConfig, getCaseTypeViewFormConfig } from './case-type-form.config';
import { CaseType, CaseTypeSearchParam, CaseTypeService, PageControl } from './case-type.service';

/**
 * 案件类型配置页面，提供案件类型列表、详情、新增、编辑和删除操作。
 */
@Component({
  selector: 'app-case-type',
  templateUrl: './case-type.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class CaseTypeComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;
  dataList: CaseType[] = [];
  searchParam: CaseTypeSearchParam = {};

  private readonly dataService = inject(CaseTypeService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly message = inject(NzMessageService);
  private readonly i18n = inject(I18nService);
  private readonly formModalService = inject(FormModalService);
  private readonly modalSrv = inject(NzModalService);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: false,
      fields: [
        { field: 'caseTypeId', label: '案件类型ID', type: QueryFieldType.INPUT, placeholder: '请输入', allowClear: true },
        { field: 'caseTypeNameCn', label: '案件类型名称', type: QueryFieldType.INPUT, placeholder: '请输入', allowClear: true },
        { field: 'caseTypeNameEn', label: '案件类型名称（英）', type: QueryFieldType.INPUT, placeholder: '请输入', allowClear: true }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '案件类型ID', field: 'caseTypeId' },
        { title: '案件类型名称', field: 'caseTypeNameCn' },
        { title: '案件类型名称（英）', field: 'caseTypeNameEn' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 180 }
      ],
      total: this.tableConfig?.total ?? 0,
      pageIndex: this.tableConfig?.pageIndex ?? 1,
      pageSize: this.tableConfig?.pageSize ?? 10,
      showCheckbox: false,
      loading: this.tableConfig?.loading ?? false
    };
  }

  getDataList(e?: NzTableQueryParams): void {
    const pageIndex = e?.pageIndex || this.tableConfig.pageIndex || 1;
    const pageSize = e?.pageSize || this.tableConfig.pageSize || 10;
    const params: PageControl = { page: pageIndex, size: pageSize, filters: this.searchParam };
    this.tableConfig = { ...this.tableConfig, loading: true, pageIndex, pageSize };

    this.dataService
      .query(params)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(res => {
        this.dataList = (res.items || []).map(item => ({ ...item, id: item.caseTypeId }));
        this.tableConfig = { ...this.tableConfig, total: res.total, pageIndex: res.page, pageSize: res.size };
        this.cdr.detectChanges();
      });
  }

  handleParamsChange(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...(params as CaseTypeSearchParam) };
    this.cdr.detectChanges();
  }

  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...(params as CaseTypeSearchParam) };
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

  add(): void {
    this.dataService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.formModalService
          .openAdd(getCaseTypeAddFormConfig())
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .create(formValue as CaseType)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  view(caseTypeId: string): void {
    this.dataService
      .getDetail(caseTypeId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const cfg = getCaseTypeViewFormConfig();
        cfg.initialData = { ...detail } as Record<string, NzSafeAny>;
        this.formModalService.open(cfg).pipe(takeUntilDestroyed(this.destroyRef)).subscribe();
      });
  }

  edit(caseTypeId: string): void {
    this.dataService
      .preUpdate(caseTypeId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        this.formModalService
          .openEdit(getCaseTypeEditFormConfig(), { ...detail.caseType } as Record<string, NzSafeAny>)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .update(formValue as CaseType)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(caseTypeId: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除案件类型配置 {caseTypeId}', { caseTypeId }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.dataService
          .delete(caseTypeId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }
}
