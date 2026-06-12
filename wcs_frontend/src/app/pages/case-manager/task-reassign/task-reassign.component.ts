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

import { TaskReassignApiService, ReassignTaskQueryRequest, ReassignTaskRow, SelectMode, IdNameView, TaskCategory } from './task-reassign-api.service';

@Component({
  selector: 'app-task-reassign',
  templateUrl: './task-reassign.component.html',
  styleUrls: ['./task-reassign.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, QueryFormComponent, DataListComponent, TranslatePipe, NzButtonModule, NzRadioModule, NzFormModule, NzSelectModule]
})
export class TaskReassignComponent implements OnInit {
  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;

  searchParam: Partial<ReassignTaskQueryRequest> = { page: 1, size: 10 };
  lastQuerySnapshot: ReassignTaskQueryRequest | null = null;

  taskCategoryOptions: SelectOption[] = [];
  positionOptions: SelectOption[] = [];
  userOptions: SelectOption[] = [];

  dataList: ReassignTaskRow[] = [];
  checkedRows: ReassignTaskRow[] = [];

  selectMode: SelectMode = 'IDS';

  // dialog state
  readonly reassignTpl = viewChild.required<TemplateRef<NzSafeAny>>('reassignTpl');
  targetPositionId: string | null = null;
  targetUserId: string | null = null;
  assignMethod: string | null = null;
  isUserRequired = false;

  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private modal = inject(NzModalService);
  private api = inject(TaskReassignApiService);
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
    this.searchParam = { ...this.searchParam, ...(params as Partial<ReassignTaskQueryRequest>) };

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
        this.loadAssignMethod(nextCategory);
      } else {
        this.assignMethod = null;
        this.isUserRequired = false;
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
        { title: '省份', field: 'province' },
        { title: '城市', field: 'city' },
        { title: '岗位ID', field: 'positionId' },
        { title: '用户ID', field: 'userId' },
        { title: '跟进时间', field: 'followUpTime' },
        { title: '最近行动代码', field: 'lastActionCode' }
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
        this.message.error(this.i18n.translate('加载任务队列失败，请稍后重试'));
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
    this.searchParam = { ...this.searchParam, ...(params as Partial<ReassignTaskQueryRequest>) };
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
    this.assignMethod = null;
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
    const req: ReassignTaskQueryRequest = {
      ...(this.searchParam as ReassignTaskQueryRequest),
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
          this.assignMethod = data?.taskCategory?.assignMethod ?? this.assignMethod;
          this.isUserRequired = (this.assignMethod || '').toUpperCase() === 'USER';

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
          this.message.error(this.i18n.translate('查询失败，请稍后重试'));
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
        if (!this.searchParam.positionId && this.positionOptions.length > 0) {
          const firstPositionId = this.positionOptions[0].value as string;
          this.searchParam = { ...this.searchParam, positionId: firstPositionId };
        }

        this.cdr.detectChanges();
      },
      error: err => {
        console.error('加载岗位失败', err);
        this.message.error(this.i18n.translate('加载岗位失败，请稍后重试'));
      }
    });
  }

  private loadAssignMethod(taskCategoryId: string): void {
    this.api.getTaskCategory(taskCategoryId).subscribe({
      next: (tc: TaskCategory | null) => {
        this.assignMethod = tc?.assignMethod ?? null;
        this.isUserRequired = (this.assignMethod || '').toUpperCase() === 'USER';
        this.cdr.detectChanges();
      },
      error: () => {
        // ignore
      }
    });
  }

  openReassignDialog(): void {
    if (!this.searchParam?.taskCategoryId) {
      this.message.warning(this.i18n.translate('请先选择任务队列'));
      return;
    }
    if (this.selectMode === 'IDS' && this.checkedRows.length === 0) {
      this.message.warning(this.i18n.translate('请先勾选至少一条任务'));
      return;
    }
    if (this.selectMode === 'ALL' && !this.lastQuerySnapshot) {
      this.message.warning(this.i18n.translate('请先执行一次查询，再使用全选全部'));
      return;
    }

    this.targetPositionId = null;
    this.targetUserId = null;
    this.userOptions = [];

    this.modal.create({
      nzTitle: this.i18n.translate('重分配'),
      nzContent: this.reassignTpl(),
      nzMaskClosable: false,
      nzOnOk: () => this.submitReassign()
    });
  }

  onTargetPositionChange(positionId: string): void {
    if (!positionId) {
      this.userOptions = [];
      this.targetUserId = null;
      this.cdr.detectChanges();
      return;
    }

    this.api.getUsersByPosition(positionId).subscribe({
      next: data => {
        const raw = data?.ajaxString ?? '';
        const csv = raw.startsWith('{') ? this.tryParseAjaxString(raw) : raw;
        const parts = (csv || '')
          .split(',')
          .map(s => s.trim())
          .filter(Boolean);
        const users = parts.filter(u => u !== '--');
        this.userOptions = users.map(u => ({ label: u, value: u }));
        this.cdr.detectChanges();
      },
      error: err => {
        console.error('加载用户失败', err);
        this.message.error(this.i18n.translate('加载用户失败，请稍后重试'));
      }
    });
  }

  private tryParseAjaxString(raw: string): string {
    try {
      const obj = JSON.parse(raw);
      return obj?.ajaxString || '';
    } catch {
      return raw;
    }
  }

  private submitReassign(): boolean {
    const taskCategoryId = this.searchParam.taskCategoryId!;
    const targetPositionId = this.targetPositionId;
    const targetUserId = this.targetUserId;

    if (!targetPositionId) {
      this.message.warning(this.i18n.translate('请选择岗位'));
      return false;
    }
    if (this.isUserRequired && !targetUserId) {
      this.message.warning(this.i18n.translate('该任务队列要求选择用户'));
      return false;
    }

    const req = {
      taskCategoryId,
      selectMode: this.selectMode,
      targetPositionId,
      targetUserId: targetUserId || undefined,
      taskIds: this.selectMode === 'IDS' ? this.checkedRows.map(r => r.taskId) : undefined,
      query: this.selectMode === 'ALL' ? this.lastQuerySnapshot || undefined : undefined
    };

    this.api.reassign(req).subscribe({
      next: resp => {
        this.message.success(this.i18n.translate('重分配完成：成功 {success}，失败 {failed}', { success: resp.success, failed: resp.failed }));
        this.checkedRows = [];
        this.getDataList();
      },
      error: err => {
        console.error('重分配失败', err);
        this.message.error(this.i18n.translate('重分配失败，请稍后重试'));
      }
    });

    // return true 关闭 modal
    return true;
  }
}
