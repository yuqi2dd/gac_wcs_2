import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs/operators';

import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getPortfolioRateEditFormConfig } from './portfolio-rate-form.config';
import { PortfolioFreqDetail, PortfolioFreqUpdateRequest, PortfolioRateService } from './portfolio-rate.service';

@Component({
  selector: 'app-portfolio-rate',
  templateUrl: './portfolio-rate.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [CommonModule, NzButtonModule, DataListComponent, TranslatePipe]
})
export class PortfolioRateComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  tableConfig: AntTableConfig = {
    headers: [],
    total: 0,
    pageIndex: 1,
    pageSize: 10,
    showCheckbox: false,
    loading: false
  };
  dataList: PortfolioFreqDetail[] = [];

  private readonly dataService = inject(PortfolioRateService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly formModalService = inject(FormModalService);
  private currentCaseTypeId = '';

  ngOnInit(): void {
    this.initTable();
    this.getDataList({ pageIndex: 1, pageSize: 10, sort: [], filter: [] });
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '催收阶段', field: 'caseTypeNameI18N' },
        { title: '频率（天数）', field: 'pflFreq' },
        { title: '更新人', field: 'updateUserNameI18N' },
        { title: '更新时间', field: 'updateTime' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 140 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  getDataList(params?: NzTableQueryParams): void {
    const pageIndex = params?.pageIndex || this.tableConfig?.pageIndex || 1;
    const pageSize = params?.pageSize || this.tableConfig?.pageSize || 10;
    this.tableConfig = { ...this.tableConfig, loading: true, pageIndex, pageSize };

    this.dataService
      .query(pageIndex, pageSize)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(res => {
        this.dataList = res.items || [];
        this.tableConfig = { ...this.tableConfig, total: res.total, pageIndex: res.page, pageSize: res.size };
        this.cdr.detectChanges();
      });
  }

  changePageSize(size: number): void {
    this.getDataList({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  reloadTable(): void {
    this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  edit(caseTypeId: string): void {
    this.dataService
      .detail(caseTypeId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        this.currentCaseTypeId = detail.caseTypeId;
        this.formModalService
          .openEdit(getPortfolioRateEditFormConfig(), { ...detail } as Record<string, NzSafeAny>)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .update(this.toRequest(formValue))
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.reloadTable());
          });
      });
  }

  private toRequest(formValue: Record<string, NzSafeAny>): PortfolioFreqUpdateRequest {
    return {
      caseTypeId: this.currentCaseTypeId,
      pflFreq: Number(formValue['pflFreq'] ?? 0)
    };
  }
}
