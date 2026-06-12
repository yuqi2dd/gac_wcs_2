import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { TaskManagerQueryStore } from '@app/pages/case-manager/task-manager-query/task-manager-query.store';
import { ActionCollectionApiService } from '@app/pages/common/action-drawer/action-collection-api.service';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { CaseEntrustmentHandlingApiService } from './case-entrustment-handling-api.service';
import { EntrustmentTaskQueryRequest, EntrustmentTaskRow } from '../case-entrustment-setting/case-entrustment-setting-api.service';

@Component({
  selector: 'app-case-entrustment-handling',
  templateUrl: './case-entrustment-handling.component.html',
  styleUrls: ['./case-entrustment-handling.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class CaseEntrustmentHandlingComponent implements OnInit {
  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;

  searchParam: Partial<EntrustmentTaskQueryRequest> = { page: 1, size: 10 };
  dataList: EntrustmentTaskRow[] = [];

  readonly actionTpl = viewChild.required<TemplateRef<NzSafeAny>>('actionTpl');

  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);
  private api = inject(CaseEntrustmentHandlingApiService);
  private router = inject(Router);
  private actionCollectionApi = inject(ActionCollectionApiService);
  private taskManagerQueryStore = inject(TaskManagerQueryStore);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.getDataList();
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        { field: 'taskCategoryId', label: '任务队列', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'phone', label: '手机号', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'customerName', label: '客户名称', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'customerIdNo', label: '证件号码', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: '银行账号', label: '账户号', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'accountNo', label: '合同号', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'overdueDaysMin', label: '逾期天数(起)', type: QueryFieldType.NUMBER, placeholder: '请输入', isCollapsible: true },
        { field: 'overdueDaysMax', label: '逾期天数(止)', type: QueryFieldType.NUMBER, placeholder: '请输入', isCollapsible: true },
        {
          field: 'isEntrustment',
          label: '是否代管',
          type: QueryFieldType.SELECT,
          options: [
            { label: '否', value: 'N' },
            { label: '是', value: 'Y' }
          ],
          allowClear: true,
          isCollapsible: true
        },
        { field: 'mandataryUser', label: '被代管人', type: QueryFieldType.INPUT, placeholder: '请输入', isCollapsible: true }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '操作', tdTemplate: this.actionTpl(), width: 120, fixed: true, fixedDir: 'right' },
        { title: '账户号', field: '银行账号' },
        { title: '客户名称', field: 'customerName' },
        { title: '证件号码', field: 'customerIdNo' },
        { title: '手机号', field: 'phone' },
        { title: '逾期天数', field: 'overdueDays' },
        { title: '州/省', field: 'stateNme' },
        { title: '城市', field: 'cityNme' },
        { title: '任务队列', field: 'taskCategoryName' },
        { title: '是否代管', field: 'isEntrustment' },
        { title: '被代管人', field: 'mandataryUser' }
      ],
      total: 0,
      showCheckbox: false,
      loading: false,
      pageSize: 10,
      pageIndex: 1
    };
  }

  handleParamsChange(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...this.searchParam, ...(params as Partial<EntrustmentTaskQueryRequest>) };
    this.cdr.detectChanges();
  }

  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...this.searchParam, ...(params as Partial<EntrustmentTaskQueryRequest>), page: 1 };
    this.getDataList();
  }

  handleReset(): void {
    this.searchParam = { page: 1, size: this.tableConfig.pageSize };
    this.dataList = [];
    this.tableConfig.total = 0;
    this.tableConfig.pageIndex = 1;
    this.cdr.detectChanges();
  }

  reloadTable(): void {
    this.getDataList();
  }

  changePageSize(size: number): void {
    this.tableConfig.pageSize = size;
  }

  getDataList(e?: NzTableQueryParams): void {
    this.tableConfig.loading = true;
    const req: EntrustmentTaskQueryRequest = {
      ...(this.searchParam as EntrustmentTaskQueryRequest),
      page: e?.pageIndex || this.tableConfig.pageIndex,
      size: e?.pageSize || this.tableConfig.pageSize
    };

    this.api
      .query(req)
      .pipe(
        finalize(() => {
          this.tableConfig.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: data => {
          this.dataList = (data.taskList.items || []).map(item => ({ ...item, id: item.taskId }));
          this.tableConfig.total = data.taskList.total;
          this.tableConfig.pageIndex = data.taskList.page;
        },
        error: () => {
          this.message.error(this.i18n.translate('代管案件处理查询失败'));
        }
      });
  }

  processTask(row: EntrustmentTaskRow): void {
    const accountId = row.accountId || '';
    const caseId = row.caseId || '';
    const taskId = row.taskId || '';
    const taskCategoryId = row.taskCategoryId || '';
    if (!accountId || !caseId) {
      this.message.warning(this.i18n.translate('缺少任务信息，无法进入处理页'));
      return;
    }

    this.taskManagerQueryStore.clear();
    this.actionCollectionApi
      .queryTaskManager({
        caseId: caseId,
        taskId: taskId,
        taskCategoryId: taskCategoryId,
        rownum: '1',
        portfolioType: null,
        taskQueue: null,
        queryType: 'taskManagerQuery'
      })
      .pipe(finalize(() => {}))
      .subscribe({
        next: resp => {
          this.taskManagerQueryStore.set(resp);
          this.router.navigate(['/default/case-manager/task-view', accountId, caseId]);
        },
        error: () => {
          this.message.warning(this.i18n.translate('初始化任务权限失败，将尝试直接进入任务详情'));
          this.router.navigate(['/default/case-manager/task-view', accountId, caseId]);
        }
      });
  }
}
