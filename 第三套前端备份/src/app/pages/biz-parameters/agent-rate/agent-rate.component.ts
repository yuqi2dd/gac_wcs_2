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
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { buildAgentRateAddFormConfig, buildAgentRateEditFormConfig, buildAgentRateViewFormConfig } from './agent-rate-form.config';
import { AgentRateDetail, AgentRateSaveRequest, AgentRateService } from './agent-rate.service';

@Component({
  selector: 'app-agent-rate',
  templateUrl: './agent-rate.component.html',
  styleUrls: ['./agent-rate.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [CommonModule, NzButtonModule, DataListComponent, TranslatePipe]
})
export class AgentRateComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  tableConfig: AntTableConfig = {
    headers: [],
    total: 0,
    pageIndex: 1,
    pageSize: 10,
    showCheckbox: false,
    loading: false
  };
  dataList: AgentRateDetail[] = [];

  private readonly dataService = inject(AgentRateService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly formModalService = inject(FormModalService);
  private readonly modalService = inject(NzModalService);

  ngOnInit(): void {
    this.initTable();
    this.getDataList({ pageIndex: 1, pageSize: 10, sort: [], filter: [] });
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '外包公司ID', field: 'agentId' },
        { title: '外包公司名称', field: 'agentName' },
        { title: '一手费率', field: 'rateFirst' },
        { title: '二手费率', field: 'rateSecond' },
        { title: '三手费率', field: 'rateThird' },
        { title: '四手费率', field: 'rateFour' },
        { title: '五手费率', field: 'rateFive' },
        { title: '六手费率', field: 'rateSix' },
        { title: '七手费率', field: 'rateSeven' },
        { title: '八手费率', field: 'rateEight' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 210 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  getDataList(params?: NzTableQueryParams): void {
    const pageIndex = params?.pageIndex || this.tableConfig.pageIndex || 1;
    const pageSize = params?.pageSize || this.tableConfig.pageSize || 10;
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

  add(): void {
    this.dataService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        const config = buildAgentRateAddFormConfig(res.agents || []);
        this.formModalService
          .openAdd(config)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .add(this.toSaveRequest(formValue))
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  view(item: AgentRateDetail): void {
    this.dataService
      .view(item.agentId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.formModalService
          .openEdit(buildAgentRateViewFormConfig(), res.record as Record<string, NzSafeAny>)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe();
      });
  }

  edit(item: AgentRateDetail): void {
    this.dataService
      .view(item.agentId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.formModalService
          .openEdit(buildAgentRateEditFormConfig(), res.record as Record<string, NzSafeAny>)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .update(this.toSaveRequest(formValue))
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.reloadTable());
          });
      });
  }

  remove(item: AgentRateDetail): void {
    this.modalService.confirm({
      nzTitle: '确认删除',
      nzContent: `确认删除外包公司费率 ${item.agentName || item.agentId} 吗？`,
      nzOkText: '确认',
      nzCancelText: '取消',
      nzOkType: 'primary',
      nzOkDanger: true,
      nzOnOk: () =>
        this.dataService
          .delete(item.agentId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }))
    });
  }

  private toSaveRequest(formValue: Record<string, NzSafeAny>): AgentRateSaveRequest {
    return {
      agentId: String(formValue['agentId'] || '').trim(),
      rateFirst: Number(formValue['rateFirst']),
      rateSecond: Number(formValue['rateSecond']),
      rateThird: Number(formValue['rateThird']),
      rateFour: Number(formValue['rateFour']),
      rateFive: Number(formValue['rateFive']),
      rateSix: Number(formValue['rateSix']),
      rateSeven: Number(formValue['rateSeven']),
      rateEight: Number(formValue['rateEight'])
    };
  }
}
