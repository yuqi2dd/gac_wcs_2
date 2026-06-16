import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit, computed, effect, inject } from '@angular/core';
import { finalize } from 'rxjs/operators';

import { CollectionMonitorService, UserTaskMonitorOption, UserTaskMonitorQueryRequest, UserTaskMonitorRow } from '@app/pages/collection-monitor/collection-monitor.service';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig, SelectOption } from '@shared/components/query-form/query-form.types';

import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';

interface UserTaskMonitorTableRow extends UserTaskMonitorRow {
  userDisplay: string;
}

@Component({
  selector: 'app-user-task-monitor',
  templateUrl: './user-task-monitor.component.html',
  styleUrl: './user-task-monitor.component.less',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, QueryFormComponent, DataListComponent]
})
export class UserTaskMonitorComponent implements OnInit {
  private cdr = inject(ChangeDetectorRef);
  private i18nService = inject(I18nService);
  private messageService = inject(NzMessageService);
  private collectionMonitorService = inject(CollectionMonitorService);

  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;

  searchParam: Partial<UserTaskMonitorQueryRequest> = {};
  positionOptions: SelectOption[] = [];
  userOptions: SelectOption[] = [];
  dataList: UserTaskMonitorTableRow[] = [];

  tableTitle = computed(() => this.i18nService.translate('实时催款查看'));

  constructor() {
    effect(() => {
      this.i18nService.locale();
      if (this.queryFormConfig && this.tableConfig) {
        this.initQueryForm();
        this.initTable();
        this.cdr.markForCheck();
      }
    });
  }

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.loadPositions();
  }

  handleParamsChange(params: Record<string, NzSafeAny>): void {
    const nextPositionId = (params['positionId'] as string | undefined) || undefined;
    const prevPositionId = this.searchParam.positionId;

    this.searchParam = { ...this.searchParam, ...(params as Partial<UserTaskMonitorQueryRequest>) };

    if (prevPositionId !== nextPositionId) {
      this.searchParam.userId = undefined;
      this.userOptions = [];
      this.updateUserOptions();

      if (nextPositionId) {
        this.loadUsers(nextPositionId);
      }
    }

    this.cdr.detectChanges();
  }

  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = { ...this.searchParam, ...(params as Partial<UserTaskMonitorQueryRequest>) };
    this.loadData();
  }

  handleReset(): void {
    this.searchParam = {};
    this.userOptions = [];
    this.updateUserOptions();
    this.loadData();
  }

  reloadTable(): void {
    this.loadData();
  }

  changePageSize(size: number): void {
    this.updateTableConfig({ pageSize: size });
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: false,
      fields: [
        {
          field: 'positionId',
          label: '岗位',
          type: QueryFieldType.SELECT,
          placeholder: '请选择',
          options: this.positionOptions,
          allowClear: true
        },
        {
          field: 'userId',
          label: '人员',
          type: QueryFieldType.SELECT,
          placeholder: '请选择',
          options: this.userOptions,
          allowClear: true
        }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '任务类别', field: 'taskCategoryName', width: 220 },
        { title: '岗位', field: 'positionName', width: 200 },
        { title: '人员', field: 'userDisplay', width: 180 },
        { title: '逾欠金额', field: 'totalOdAmt', width: 160 },
        { title: '剩余金额', field: 'residueTotalAmt', width: 160 },
        { title: '已处理', field: 'processed', width: 120 },
        { title: '未处理', field: 'untreated', width: 120 }
      ],
      total: this.dataList.length,
      loading: false,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      showPagination: false,
      needNoScroll: true,
      isNormalTable: true
    };
  }

  private loadPositions(): void {
    this.collectionMonitorService.getUserTaskMonitorPositions().subscribe({
      next: (positions: UserTaskMonitorOption[]) => {
        this.positionOptions = positions.map(position => ({
          label: `${position.name} (${position.id})`,
          value: position.id
        }));
        this.updatePositionOptions();
        this.loadData();
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('Load user task monitor positions error:', error);
        this.messageService.error(this.i18nService.translate('加载岗位选项失败'));
      }
    });
  }

  private loadUsers(positionId: string): void {
    this.collectionMonitorService.getUserTaskMonitorUsers(positionId).subscribe({
      next: (users: UserTaskMonitorOption[]) => {
        this.userOptions = users.map(user => ({
          label: `${user.name} (${user.id})`,
          value: user.id
        }));
        this.updateUserOptions();
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('Load user task monitor users error:', error);
        this.messageService.error(this.i18nService.translate('加载人员选项失败'));
      }
    });
  }

  private loadData(): void {
    const req: UserTaskMonitorQueryRequest = {
      positionId: this.normalize(this.searchParam.positionId),
      userId: this.normalize(this.searchParam.userId)
    };

    this.updateTableConfig({ loading: true });
    this.cdr.detectChanges();

    this.collectionMonitorService
      .queryUserTaskMonitor(req)
      .pipe(
        finalize(() => {
          this.updateTableConfig({ loading: false });
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: (rows: UserTaskMonitorRow[]) => {
          this.dataList = rows.map(row => ({
            ...row,
            userDisplay: row.userName || row.userId || '-'
          }));
          this.updateTableConfig({ total: this.dataList.length });
          this.cdr.detectChanges();
        },
        error: error => {
          console.error('Load user task monitor rows error:', error);
          this.dataList = [];
          this.updateTableConfig({ total: 0 });
          this.messageService.error(this.i18nService.translate('加载实时催款查看数据失败'));
        }
      });
  }

  private updateTableConfig(patch: Partial<AntTableConfig>): void {
    this.tableConfig = {
      ...this.tableConfig,
      ...patch
    };
  }

  private updatePositionOptions(): void {
    const positionField = this.queryFormConfig.fields.find(field => field.field === 'positionId');
    if (positionField) {
      positionField.options = this.positionOptions;
    }
  }

  private updateUserOptions(): void {
    const userField = this.queryFormConfig.fields.find(field => field.field === 'userId');
    if (userField) {
      userField.options = this.userOptions;
    }
  }

  private normalize(value: string | undefined): string | undefined {
    if (!value) {
      return undefined;
    }
    const normalized = value.trim();
    return normalized ? normalized : undefined;
  }
}
