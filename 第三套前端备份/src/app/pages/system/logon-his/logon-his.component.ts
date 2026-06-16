import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { SearchCommonVO } from '@app/core/services/types';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { formatDateTime } from '@utils/date';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { LogonHisQueryParams, LogonHisRecord, LogonHisService } from './logon-his.service';

interface LogonHisSearchForm {
  userId?: string;
  clientIp?: string;
  loginTimeStart?: Date | null;
  loginTimeEnd?: Date | null;
}

@Component({
  selector: 'app-logon-his',
  templateUrl: './logon-his.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, NzDatePickerModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class LogonHisComponent implements OnInit {
  readonly loginTimeStartTpl = viewChild.required<TemplateRef<NzSafeAny>>('loginTimeStartTpl');
  readonly loginTimeEndTpl = viewChild.required<TemplateRef<NzSafeAny>>('loginTimeEndTpl');
  readonly loginResultTpl = viewChild.required<TemplateRef<NzSafeAny>>('loginResultTpl');

  queryFormConfig!: QueryFormConfig;
  searchParam: LogonHisSearchForm = {};
  tableConfig!: AntTableConfig;
  dataList: LogonHisRecord[] = [];

  private readonly destroyRef = inject(DestroyRef);
  private readonly logonHisService = inject(LogonHisService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly message = inject(NzMessageService);
  private readonly i18n = inject(I18nService);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.getDataList({ pageIndex: 1, pageSize: 10, sort: [], filter: [] });
  }

  handleParamsChange(params: LogonHisSearchForm): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: LogonHisSearchForm): void {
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
    const req: SearchCommonVO<LogonHisQueryParams> = {
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      pageSize: query?.pageSize || this.tableConfig.pageSize,
      filters: this.buildFilters(this.searchParam)
    };

    this.logonHisService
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
        this.tableConfig = { ...this.tableConfig, total: page.total, pageIndex: page.pageIndex, pageSize: page.pageSize };
        this.cdr.detectChanges();
      });
  }

  getLoginResult(record: LogonHisRecord): string {
    return record.loginResult || record.logoutType || '-';
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: false,
      defaultCollapsed: false,
      fields: [
        { field: 'userId', label: '用户ID', type: QueryFieldType.INPUT, placeholder: '请输入用户ID' },
        { field: 'clientIp', label: '客户端IP', type: QueryFieldType.INPUT, placeholder: '请输入客户端IP' },
        { field: 'loginTimeStart', label: '登录开始时间', type: QueryFieldType.CUSTOM, template: this.loginTimeStartTpl() },
        { field: 'loginTimeEnd', label: '登录结束时间', type: QueryFieldType.CUSTOM, template: this.loginTimeEndTpl() }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '用户ID', field: 'userId' },
        { title: '客户端IP', field: 'clientIp' },
        { title: '登录时间', field: 'loginTime', formatter: value => formatDateTime(value) },
        { title: '退出时间', field: 'logoutTime', formatter: value => formatDateTime(value) },
        { title: '登录结果', tdTemplate: this.loginResultTpl() }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  private buildFilters(params: LogonHisSearchForm): LogonHisQueryParams {
    return {
      userId: params.userId?.trim() || undefined,
      clientIp: params.clientIp?.trim() || undefined,
      loginTimeStart: params.loginTimeStart ? formatDateTime(params.loginTimeStart) : undefined,
      loginTimeEnd: params.loginTimeEnd ? formatDateTime(params.loginTimeEnd) : undefined
    };
  }
}
