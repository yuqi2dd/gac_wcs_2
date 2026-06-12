import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs/operators';

import { BatchJobMonitorRow, BatchJobMonitorService, BatchTaskDetailResponse } from '@app/pages/batch/batch-job-monitor/batch-job-monitor.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { formatDate } from '@utils/date';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';
import { I18nService } from '@app/core/services/common/i18n.service';

interface BatchQueryParam {
  bizDate?: Date;
}

@Component({
  selector: 'app-batch-job-monitor',
  templateUrl: './batch-job-monitor.component.html',
  styleUrls: ['./batch-job-monitor.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class BatchJobMonitorComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly detailTpl = viewChild.required<TemplateRef<NzSafeAny>>('detailTpl');

  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;
  dataList: Array<BatchJobMonitorRow & { id: string; dayWindow: string }> = [];
  queryParam: BatchQueryParam = {};

  currentDetail: BatchTaskDetailResponse | null = null;

  private service = inject(BatchJobMonitorService);
  private cdr = inject(ChangeDetectorRef);
  private destroyRef = inject(DestroyRef);
  private message = inject(NzMessageService);
  private modalSrv = inject(NzModalService);
  private i18nService = inject(I18nService);
  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.loadJobs();
  }

  handleParamsChange(params: BatchQueryParam): void {
    this.queryParam = { ...this.queryParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: BatchQueryParam): void {
    this.queryParam = { ...this.queryParam, ...params };
    this.loadJobs();
  }

  handleReset(): void {
    this.queryParam = {};
    this.loadJobs();
  }

  getDataList(_query?: NzTableQueryParams): void {
    this.loadJobs();
  }

  changePageSize(_size: number): void {
    // No-op: 当前接口返回全量作业列表，页面不启用分页大小切换。
  }

  reloadTable(): void {
    this.loadJobs(true);
  }

  viewTaskDetails(item: BatchJobMonitorRow): void {
    const bizDate = this.queryParam.bizDate ? formatDate(this.queryParam.bizDate, 'yyyy-MM-dd', '') : undefined;

    this.service
      .queryTaskDetails(item.jobFullName, bizDate || undefined)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        this.currentDetail = detail;
        this.modalSrv.create({
          nzTitle: `${this.i18nService.translate(item.jobFullName)} - ${detail.bizDate}`,
          nzContent: this.detailTpl(),
          nzMaskClosable: true,
          nzFooter: null,
          nzWidth: 860
        });
        this.cdr.detectChanges();
      });
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: false,
      fields: [
        {
          field: 'bizDate',
          label: '业务日期',
          type: QueryFieldType.DATE,
          placeholder: '请选择',
          allowClear: true
        }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '作业标识', field: 'jobFullNameTitle' },
        { title: '执行模式', field: 'mode' },
        { title: '状态', field: 'status' },
        { title: '上次执行时间', field: 'lastScheduleTime' },
        { title: '下次执行时间', field: 'nextScheduleTime' },
        { title: '日间时段', field: 'dayWindow' },
        { title: '间隔(分钟)', field: 'intervalTime' },
        { title: '操作', tdTemplate: this.operationTpl() }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showPagination: false,
      showCheckbox: false,
      loading: false
    };
  }

  private loadJobs(showToast: boolean = false): void {
    const bizDate = this.queryParam.bizDate ? formatDate(this.queryParam.bizDate, 'yyyy-MM-dd', '') : undefined;

    this.tableConfig = { ...this.tableConfig, loading: true };
    this.service
      .queryJobs(bizDate || undefined)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(list => {
        this.dataList = (list || []).map(item => ({
          ...item,
          id: item.jobFullName,
          jobFullNameTitle: this.i18nService.translate(item.jobFullName),
          dayWindow: item.dayStartTime && item.dayEndTime ? `${item.dayStartTime} - ${item.dayEndTime}` : ''
        }));
        this.tableConfig = { ...this.tableConfig, total: this.dataList.length };
        if (showToast) {
          this.message.success('OK');
        }
        this.cdr.detectChanges();
      });
  }
}
