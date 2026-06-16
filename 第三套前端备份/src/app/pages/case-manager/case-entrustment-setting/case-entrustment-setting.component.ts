import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig, SelectOption } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { CaseEntrustmentSettingApiService, EntrustmentTaskQueryRequest, EntrustmentTaskRow, IdNameView, SaveEntrustmentRequest } from './case-entrustment-setting-api.service';

@Component({
  selector: 'app-case-entrustment-setting',
  templateUrl: './case-entrustment-setting.component.html',
  styleUrls: ['./case-entrustment-setting.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, QueryFormComponent, DataListComponent, TranslatePipe, NzButtonModule, NzFormModule, NzSelectModule, NzInputModule]
})
export class CaseEntrustmentSettingComponent implements OnInit {
  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;

  searchParam: Partial<EntrustmentTaskQueryRequest> = { page: 1, size: 10 };

  taskCategoryOptions: SelectOption[] = [];
  dataList: EntrustmentTaskRow[] = [];
  checkedRows: EntrustmentTaskRow[] = [];

  readonly entrustmentTpl = viewChild.required<TemplateRef<NzSafeAny>>('entrustmentTpl');
  targetPositionId: string | null = null;
  targetUserIds: string[] = [];
  days: number | null = null;
  remark = '';

  positionOptions: SelectOption[] = [];
  userOptions: SelectOption[] = [];

  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private modal = inject(NzModalService);
  private i18n = inject(I18nService);
  private api = inject(CaseEntrustmentSettingApiService);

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
        const field = this.queryFormConfig.fields.find(f => f.field === 'taskCategoryId');
        if (field) {
          field.options = this.taskCategoryOptions;
        }
        this.cdr.detectChanges();
      },
      error: () => {
        this.message.error(this.i18n.translate('加载任务队列失败'));
      }
    });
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
    this.checkedRows = [];
    this.dataList = [];
    this.tableConfig.total = 0;
    this.tableConfig.pageIndex = 1;
    this.cdr.detectChanges();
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

  getDataList(e?: NzTableQueryParams): void {
    if (!this.searchParam?.taskCategoryId) {
      this.tableConfig.loading = false;
      this.message.warning(this.i18n.translate('请先选择任务队列'));
      this.cdr.detectChanges();
      return;
    }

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
          this.message.error(this.i18n.translate('查询失败'));
        }
      });
  }

  openEntrustmentDialog(): void {
    if (this.checkedRows.length === 0) {
      this.message.warning(this.i18n.translate('请至少勾选一条任务'));
      return;
    }
    const invalid = this.checkedRows.some(r => (r.isEntrustment || '').toUpperCase() === 'Y');
    if (invalid) {
      this.message.warning(this.i18n.translate('包含已代管任务，不能重复设置代管'));
      return;
    }

    this.targetPositionId = null;
    this.targetUserIds = [];
    this.days = null;
    this.remark = '';
    this.positionOptions = [];
    this.userOptions = [];

    this.loadPositionsByCategory();

    this.modal.create({
      nzTitle: this.i18n.translate('代管设置'),
      nzContent: this.entrustmentTpl(),
      nzMaskClosable: false,
      nzOnOk: () => this.submitEntrustment()
    });
  }

  private loadPositionsByCategory(): void {
    const taskCategoryId = this.searchParam.taskCategoryId;
    this.api.getPositionsByCategory(taskCategoryId).subscribe({
      next: list => {
        this.positionOptions = (list || []).map(p => ({ label: `${p.name} (${p.id})`, value: p.id }));
        this.cdr.detectChanges();
      },
      error: () => {
        this.message.error(this.i18n.translate('加载岗位失败'));
      }
    });
  }

  onTargetPositionChange(positionId: string): void {
    this.targetUserIds = [];
    if (!positionId) {
      this.userOptions = [];
      this.cdr.detectChanges();
      return;
    }

    this.userOptions = [];
    this.api.getUsersByPosition(positionId).subscribe({
      next: data => {
        const raw = data?.ajaxString ?? '';
        const parsed = this.tryParseAjaxString(raw);
        const parts = (parsed || '')
          .split(',')
          .map(s => s.trim())
          .filter(Boolean)
          .filter(u => u !== '--');
        this.userOptions = parts.map(u => ({ label: u, value: u }));
        this.cdr.detectChanges();
      },
      error: () => {
        this.message.error(this.i18n.translate('加载用户失败'));
      }
    });
  }

  private tryParseAjaxString(raw: string): string {
    try {
      const parsed = JSON.parse(raw);
      if (typeof parsed === 'string') {
        return parsed;
      }
      return parsed?.ajaxString || '';
    } catch {
      return raw;
    }
  }

  private submitEntrustment(): boolean {
    if (!this.targetPositionId) {
      this.message.warning(this.i18n.translate('请选择岗位'));
      return false;
    }
    if (!this.targetUserIds || this.targetUserIds.length === 0) {
      this.message.warning(this.i18n.translate('请选择代管人'));
      return false;
    }
    if (!this.days || this.days <= 0) {
      this.message.warning(this.i18n.translate('代管天数必须为正整数'));
      return false;
    }
    if ((this.remark || '').length > 300) {
      this.message.warning(this.i18n.translate('备注长度不能超过300字符'));
      return false;
    }

    const req: SaveEntrustmentRequest = {
      taskIds: this.checkedRows.map(r => r.taskId),
      targetPositionId: this.targetPositionId,
      targetUserIds: this.targetUserIds,
      days: this.days,
      remark: this.remark || undefined
    };

    this.api.saveEntrustment(req).subscribe({
      next: resp => {
        this.message.success(this.i18n.translate('代管设置完成：成功{success}笔，失败{failed}笔', { success: resp.success, failed: resp.failed }));
        this.checkedRows = [];
        this.getDataList();
      },
      error: () => {
        this.message.error(this.i18n.translate('代管设置失败'));
      }
    });
    return true;
  }

  cancelEntrustment(): void {
    if (this.checkedRows.length === 0) {
      this.message.warning(this.i18n.translate('请至少勾选一条任务'));
      return;
    }
    const invalid = this.checkedRows.some(r => (r.isEntrustment || '').toUpperCase() !== 'Y');
    if (invalid) {
      this.message.warning(this.i18n.translate('包含未代管任务，不能执行取消代管'));
      return;
    }

    this.modal.confirm({
      nzTitle: this.i18n.translate('确认取消代管'),
      nzContent: this.i18n.translate('确认对选中任务执行取消代管？'),
      nzOnOk: () => {
        const taskIds = this.checkedRows.map(r => r.taskId);
        this.api.cancelEntrustment(taskIds).subscribe({
          next: resp => {
            this.message.success(this.i18n.translate('取消代管完成：成功{success}笔，失败{failed}笔', { success: resp.success, failed: resp.failed }));
            this.checkedRows = [];
            this.getDataList();
          },
          error: () => {
            this.message.error(this.i18n.translate('取消代管失败'));
          }
        });
      }
    });
  }
}
