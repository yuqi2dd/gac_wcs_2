import { CommonModule } from '@angular/common';
import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef, inject, TemplateRef, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFormConfig, QueryFieldType, SelectOption } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzRadioModule } from 'ng-zorro-antd/radio';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { TaskQueueTransferApiService, TaskQueueTransferQueryRequest, TaskQueueTransferRow, SelectMode, IdNameView, TaskCategory } from './task-queue-transfer-api.service';

@Component({
  selector: 'app-task-queue-transfer',
  templateUrl: './task-queue-transfer.component.html',
  styleUrls: ['./task-queue-transfer.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, QueryFormComponent, DataListComponent, TranslatePipe, NzButtonModule, NzRadioModule, NzFormModule, NzSelectModule]
})
export class TaskQueueTransferComponent implements OnInit {
  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;

  searchParam: Partial<TaskQueueTransferQueryRequest> = { page: 1, size: 10 };
  lastQuerySnapshot: TaskQueueTransferQueryRequest | null = null;

  taskCategoryOptions: SelectOption[] = [];
  positionOptions: SelectOption[] = [];
  userOptions: SelectOption[] = [];

  dialogTaskCategoryOptions: SelectOption[] = [];
  dialogPositionOptions: SelectOption[] = [];
  dialogUserOptions: SelectOption[] = [];

  dataList: TaskQueueTransferRow[] = [];
  checkedRows: TaskQueueTransferRow[] = [];

  selectMode: SelectMode = 'IDS';

  // dialog state
  readonly reassignTpl = viewChild.required<TemplateRef<NzSafeAny>>('reassignTpl');
  targetTaskCategoryId: string | null = null;
  targetPositionId: string | null = null;
  targetUserId: string | null = null;
  dialogAssignMethod: string | null = null;
  isUserRequired = false;

  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private modal = inject(NzModalService);
  private api = inject(TaskQueueTransferApiService);
  private i18n = inject(I18nService);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.loadTaskCategories();
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        {
          field: 'taskCategoryId',
          label: '任务队列',
          type: QueryFieldType.SELECT,
          placeholder: '请选择',
          options: this.taskCategoryOptions,
          required: true,
          allowClear: true
        },
        {
          field: 'positionId',
          label: '岗位',
          type: QueryFieldType.SELECT,
          placeholder: '请选择',
          options: this.positionOptions,
          allowClear: true
        },
        { field: 'userId', label: '用户ID', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'phone', label: '电话号码', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'customerName', label: '客户姓名', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'customerIdNo', label: '身份证', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: '银行账号', label: '账户号', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'accountNo', label: '账号', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'occupationType', label: '职业类型', type: QueryFieldType.INPUT, placeholder: '请输入', isCollapsible: true },
        { field: 'contractStatus', label: '合同状态', type: QueryFieldType.INPUT, placeholder: '请输入', isCollapsible: true },
        { field: 'ptpResult', label: 'PTP结果', type: QueryFieldType.INPUT, placeholder: '请输入', isCollapsible: true },
        { field: 'loanTerms', label: '贷款期数', type: QueryFieldType.NUMBER, placeholder: '请输入', isCollapsible: true },
        { field: 'loanAmountMin', label: '贷款金额最小值', type: QueryFieldType.NUMBER, placeholder: '请输入', isCollapsible: true },
        { field: 'loanAmountMax', label: '贷款金额最大值', type: QueryFieldType.NUMBER, placeholder: '请输入', isCollapsible: true },
        { field: 'unpaidTerms', label: '未偿还期数', type: QueryFieldType.NUMBER, placeholder: '请输入', isCollapsible: true },
        { field: 'repaymentDay', label: '还款日', type: QueryFieldType.INPUT, placeholder: '请输入', isCollapsible: true },
        { field: 'overdueDaysMin', label: '逾期天数最小值', type: QueryFieldType.NUMBER, placeholder: '请输入', isCollapsible: true },
        { field: 'overdueDaysMax', label: '逾期天数最大值', type: QueryFieldType.NUMBER, placeholder: '请输入', isCollapsible: true },
        { field: 'province', label: '省份', type: QueryFieldType.INPUT, placeholder: '请输入', isCollapsible: true },
        { field: 'city', label: '城市', type: QueryFieldType.INPUT, placeholder: '请输入', isCollapsible: true },
        {
          field: 'firstOrderField',
          label: '排序字段',
          type: QueryFieldType.SELECT,
          options: [
            { label: '逾期天数', value: 'overdueDays' },
            { label: '逾期金额', value: 'overdueAmount' },
            { label: '跟进时间', value: 'followUpTime' }
          ],
          allowClear: true,
          isCollapsible: true
        },
        {
          field: 'firstSort',
          label: '排序方向',
          type: QueryFieldType.SELECT,
          options: [
            { label: '降序', value: 'desc' },
            { label: '升序', value: 'asc' }
          ],
          allowClear: true,
          isCollapsible: true
        }
      ]
    };
  }

  handleParamsChange(params: Record<string, NzSafeAny>): void {
    const prevCategory = this.searchParam.taskCategoryId;
    const nextCategory = params['taskCategoryId'] as string | undefined;

    // 让 QueryForm 的 [ngModel] 能回写（否则会一直显示 placeholder）
    this.searchParam = { ...this.searchParam, ...(params as Partial<TaskQueueTransferQueryRequest>) };

    const categoryChanged = prevCategory !== nextCategory;
    if (categoryChanged) {
      this.positionOptions = [];
      this.userOptions = [];
      this.searchParam.positionId = undefined;
      this.searchParam.userId = undefined;
      this.updatePositionOptions();

      this.checkedRows = [];
      this.dataList = [];
      this.lastQuerySnapshot = null;
      this.tableConfig.total = 0;
      this.tableConfig.pageIndex = 1;

      if (nextCategory) {
        this.loadPositions(nextCategory);
      } else {
        // keep dialog state independent
      }
    }

    this.cdr.detectChanges();
  }

  private updateTaskCategoryOptions(): void {
    const taskCategoryField = this.queryFormConfig.fields.find(f => f.field === 'taskCategoryId');
    if (taskCategoryField) {
      taskCategoryField.options = this.taskCategoryOptions;
    }
  }

  private updatePositionOptions(): void {
    const positionField = this.queryFormConfig.fields.find(f => f.field === 'positionId');
    if (positionField) {
      positionField.options = this.positionOptions;
    }
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '账户号', field: '银行账号' },
        { title: '客户姓名', field: 'customerName' },
        { title: '逾期天数', field: 'overdueDays' },
        { title: '逾期金额', field: 'overdueAmount' },
        { title: '城市', field: 'city' },
        { title: '岗位', field: 'positionName' },
        { title: '用户', field: 'userNameCn' },
        { title: '跟进时间', field: 'followUpTime' }
      ],
      total: 0,
      showCheckbox: true,
      loading: false,
      pageSize: 10,
      pageIndex: 1
    };
  }

  private loadTaskCategories(): void {
    this.api.getTaskCategories().subscribe({
      next: (list: IdNameView[]) => {
        this.taskCategoryOptions = (list || []).map(item => ({
          label: `${item.name} (${item.id})`,
          value: item.id
        }));
        this.updateTaskCategoryOptions();
        this.cdr.detectChanges();
      },
      error: err => {
        console.error('加载任务队列失败', err);
        this.message.error(this.i18n.translate('加载任务队列失败'));
      }
    });
  }

  selectedChecked(rows: NzSafeAny): void {
    this.checkedRows = [...rows];
  }

  reloadTable(): void {
    this.getDataList();
  }

  changePageSize(size: number): void {
    this.tableConfig.pageSize = size;
  }

  onSelectModeChange(mode: SelectMode): void {
    this.selectMode = mode;
    if (mode === 'ALL') {
      // 避免误以为只会重分配已勾选项
      this.checkedRows = [];
    }
    this.cdr.detectChanges();
  }

  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...this.searchParam, ...(params as Partial<TaskQueueTransferQueryRequest>) };
    this.searchParam.page = 1;

    // 仅点击“搜索”时查询列表；队列联动加载在 handleParamsChange 里做
    this.getDataList();
  }

  handleReset(): void {
    this.searchParam = { page: 1, size: this.tableConfig.pageSize };
    this.lastQuerySnapshot = null;
    this.checkedRows = [];
    this.dataList = [];
    this.positionOptions = [];
    this.userOptions = [];
    this.isUserRequired = false;

    this.tableConfig.total = 0;
    this.tableConfig.pageIndex = 1;
    this.cdr.detectChanges();
  }

  getDataList(e?: NzTableQueryParams): void {
    if (!this.searchParam?.taskCategoryId) {
      this.tableConfig.loading = false;
      this.message.warning(this.i18n.translate('请先选择任务队列'));
      this.cdr.detectChanges();
      return;
    }

    this.tableConfig.loading = true;
    const req: TaskQueueTransferQueryRequest = {
      ...(this.searchParam as TaskQueueTransferQueryRequest),
      page: e?.pageIndex || this.tableConfig.pageIndex,
      size: e?.pageSize || this.tableConfig.pageSize,
      taskCategoryId: this.searchParam.taskCategoryId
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
          this.dataList = (data.taskList.items || []).map(item => ({
            ...item,
            id: item.taskId
          }));
          this.tableConfig.total = data.taskList.total;
          this.tableConfig.pageIndex = data.taskList.page;

          this.lastQuerySnapshot = req;
        },
        error: err => {
          console.error('查询失败', err);
          this.message.error(this.i18n.translate('查询失败'));
        }
      });
  }

  private loadPositions(taskCategoryId: string): void {
    this.api.getPositionsByCategory(taskCategoryId).subscribe({
      next: (list: IdNameView[]) => {
        this.positionOptions = (list || []).map(p => ({
          label: `${p.name} (${p.id})`,
          value: p.id
        }));
        this.updatePositionOptions();

        // 默认选择第一个岗位（仅当当前未选岗位时）
        // if (!this.searchParam.positionId && this.positionOptions.length > 0) {
        //   const firstPositionId = this.positionOptions[0].value as string;
        //   this.searchParam = { ...this.searchParam, positionId: firstPositionId };
        // }

        this.cdr.detectChanges();
      },
      error: err => {
        console.error('加载岗位失败', err);
        this.message.error(this.i18n.translate('加载岗位失败'));
      }
    });
  }

  transferQueue(): void {
    if (!this.searchParam?.taskCategoryId) {
      this.message.warning(this.i18n.translate('请先选择任务队列'));
      return;
    }
    if (this.selectMode === 'IDS' && this.checkedRows.length === 0) {
      this.message.warning(this.i18n.translate('请至少勾选一条记录'));
      return;
    }
    if (this.selectMode === 'ALL' && !this.lastQuerySnapshot) {
      this.message.warning(this.i18n.translate('请先点击搜索再选择“全选全部”'));
      return;
    }

    this.dialogTaskCategoryOptions = [...this.taskCategoryOptions];
    this.targetTaskCategoryId = null;
    this.targetPositionId = null;
    this.targetUserId = null;
    this.dialogPositionOptions = [];
    this.dialogUserOptions = [];
    this.dialogAssignMethod = null;
    this.isUserRequired = false;

    this.modal.create({
      nzTitle: this.i18n.translate('批量转队'),
      nzContent: this.reassignTpl(),
      nzMaskClosable: false,
      nzOnOk: () => this.submitTransfer()
    });
  }

  onTargetTaskCategoryChange(taskCategoryId: string): void {
    this.targetTaskCategoryId = taskCategoryId || null;
    this.dialogPositionOptions = [];
    this.dialogUserOptions = [];
    this.targetPositionId = null;
    this.targetUserId = null;
    this.dialogAssignMethod = null;
    this.isUserRequired = false;

    if (!taskCategoryId) {
      this.cdr.detectChanges();
      return;
    }

    this.api.getTaskCategory(taskCategoryId).subscribe({
      next: (tc: TaskCategory | null) => {
        this.dialogAssignMethod = tc?.assignMethod ?? null;
        this.isUserRequired = (this.dialogAssignMethod || '').toUpperCase() === 'USER';
        this.cdr.detectChanges();
      },
      error: () => {
        // ignore
      }
    });

    this.api.getPositionsByCategory(taskCategoryId).subscribe({
      next: (list: IdNameView[]) => {
        this.dialogPositionOptions = (list || []).map(p => ({
          label: `${p.name} (${p.id})`,
          value: p.id
        }));
        this.cdr.detectChanges();
      },
      error: err => {
        console.error('加载岗位失败', err);
        this.message.error(this.i18n.translate('加载岗位失败'));
      }
    });
  }

  onTargetPositionChange(positionId: string): void {
    if (!positionId) {
      this.dialogUserOptions = [];
      this.targetUserId = null;
      this.cdr.detectChanges();
      return;
    }

    this.api.getUsersByPosition(positionId).subscribe({
      next: data => {
        const raw = data?.ajaxString ?? '';
        const csv = this.normalizeAjaxString(raw);
        const parts = (csv || '')
          .split(',')
          .map(s => s.trim())
          .filter(Boolean);
        const users = parts.filter(u => u !== '--');
        this.dialogUserOptions = users.map(u => ({ label: u, value: u }));
        this.cdr.detectChanges();
      },
      error: err => {
        console.error('加载用户失败', err);
        this.message.error(this.i18n.translate('加载用户失败'));
      }
    });
  }

  private normalizeAjaxString(raw: string): string {
    const trimmed = raw?.trim?.() ?? '';
    if (!trimmed) {
      return '';
    }

    if (trimmed.startsWith('{') || trimmed.startsWith('"') || trimmed.startsWith('[')) {
      try {
        const parsed = JSON.parse(trimmed) as NzSafeAny;
        if (typeof parsed === 'string') {
          return parsed;
        }
        if (Array.isArray(parsed)) {
          return parsed.join(',');
        }
        return parsed?.ajaxString || '';
      } catch {
        return trimmed.replace(/^"|"$/g, '');
      }
    }

    return trimmed;
  }

  private submitTransfer(): boolean {
    const taskCategoryId = this.searchParam.taskCategoryId!;
    const targetTaskCategoryId = this.targetTaskCategoryId;
    const targetPositionId = this.targetPositionId;
    const targetUserId = this.targetUserId;

    if (!targetTaskCategoryId) {
      this.message.warning(this.i18n.translate('请选择目标任务队列'));
      return false;
    }
    if (!targetPositionId) {
      this.message.warning(this.i18n.translate('请选择岗位'));
      return false;
    }
    if (this.isUserRequired && !targetUserId) {
      this.message.warning(this.i18n.translate('当前队列分配方式为 USER，用户必填'));
      return false;
    }

    const req = {
      taskCategoryId,
      targetTaskCategoryId,
      selectMode: this.selectMode,
      targetPositionId,
      targetUserId: targetUserId || undefined,
      taskIds: this.selectMode === 'IDS' ? this.checkedRows.map(r => r.taskId) : undefined,
      query: this.selectMode === 'ALL' ? this.lastQuerySnapshot || undefined : undefined
    };

    this.api.transfer(req).subscribe({
      next: resp => {
        this.message.success(
          this.i18n.translate('批量转队完成：成功 {success}，失败 {failed}', {
            success: resp.success ?? 0,
            failed: resp.failed ?? 0
          })
        );
        this.checkedRows = [];
        this.getDataList();
      },
      error: err => {
        console.error('批量转队失败', err);
        this.message.error(this.i18n.translate('批量转队失败'));
      }
    });

    // return true 关闭 modal
    return true;
  }
}
