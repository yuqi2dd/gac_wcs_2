import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { SearchCommonVO } from '@core/services/types';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { formatDateTime } from '@utils/date';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { SensitiveOperationQueryParams, SensitiveOperationRecord, SensitiveOperationService } from './sensitive-operation.service';

interface SensitiveOperationSearchForm {
  modelType?: string;
  operateType?: string;
  operator?: string;
  operateTimeRange?: Date[] | null;
}

@Component({
  selector: 'app-sensitive-operation',
  templateUrl: './sensitive-operation.component.html',
  styleUrls: ['./sensitive-operation.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class SensitiveOperationComponent implements OnInit {
  queryFormConfig!: QueryFormConfig;
  searchParam: SensitiveOperationSearchForm = {};
  tableConfig!: AntTableConfig;
  dataList: SensitiveOperationRecord[] = [];

  private destroyRef = inject(DestroyRef);
  private sensitiveOperationService = inject(SensitiveOperationService);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleParamsChange(params: SensitiveOperationSearchForm): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: SensitiveOperationSearchForm): void {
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
    const req: SearchCommonVO<SensitiveOperationQueryParams> = {
      pageSize: this.tableConfig.pageSize,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      filters: this.buildFilters(this.searchParam)
    };

    this.sensitiveOperationService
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

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: false,
      defaultCollapsed: false,
      fields: [
        { field: 'modelType', label: '模块类型', type: QueryFieldType.INPUT },
        { field: 'operateType', label: '操作类型', type: QueryFieldType.INPUT },
        { field: 'operator', label: '操作人', type: QueryFieldType.INPUT },
        { field: 'operateTimeRange', label: '操作时间', type: QueryFieldType.DATE_RANGE }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '模块类型', field: 'modelType' },
        { title: '操作类型', field: 'operateType' },
        { title: '操作人', field: 'operator' },
        { title: '操作时间', field: 'operateTime', formatter: value => formatDateTime(value) },
        { title: '操作内容', field: 'content' }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  private buildFilters(params: SensitiveOperationSearchForm): SensitiveOperationQueryParams {
    const { operateTimeFrom, operateTimeTo } = this.mapDateRange(params.operateTimeRange);
    return {
      modelType: params.modelType?.trim() || undefined,
      operateType: params.operateType?.trim() || undefined,
      operator: params.operator?.trim() || undefined,
      operateTimeFrom,
      operateTimeTo
    };
  }

  private mapDateRange(range?: Date[] | null): { operateTimeFrom?: string; operateTimeTo?: string } {
    if (!range || range.length < 2 || !range[0] || !range[1]) {
      return {};
    }
    const start = new Date(range[0]);
    start.setHours(0, 0, 0, 0);
    const end = new Date(range[1]);
    end.setHours(23, 59, 59, 999);
    return {
      operateTimeFrom: formatDateTime(start),
      operateTimeTo: formatDateTime(end)
    };
  }
}
