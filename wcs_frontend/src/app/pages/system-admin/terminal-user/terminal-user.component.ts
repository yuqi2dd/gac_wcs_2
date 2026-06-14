import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnDestroy, OnInit, TemplateRef, computed, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Subscription, forkJoin, of } from 'rxjs';
import { catchError, finalize, switchMap } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { FormSelectOption } from '@shared/components/form-modal/form-modal.types';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig, SelectOption } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getTerminalUserAddFormConfig, getTerminalUserEditFormConfig } from './terminal-user-form';
import { TerminalUserCreateRequest, TerminalUserOption, TerminalUserPreAddResponse, TerminalUserQueryFilters, TerminalUserQueryParams, TerminalUserRow, TerminalUserService, TerminalUserUpdateRequest } from './terminal-user.service';

@Component({
  selector: 'app-terminal-user',
  templateUrl: './terminal-user.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class TerminalUserComponent implements OnInit, OnDestroy {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  queryFormConfig!: QueryFormConfig;
  searchParam: TerminalUserQueryFilters = {};
  tableConfig!: AntTableConfig;
  dataList: TerminalUserRow[] = [];

  private readonly currentLocale = computed(() => this.i18n.locale());
  private readonly destroyRef = inject(DestroyRef);
  private readonly terminalUserService = inject(TerminalUserService);
  private readonly formModalService = inject(FormModalService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly message = inject(NzMessageService);
  private readonly i18n = inject(I18nService);
  private readonly modalSrv = inject(NzModalService);

  private localeSub?: Subscription;
  private validOptions: SelectOption[] = [];
  private monitorOptions: SelectOption[] = [];
  private leaderOptions: SelectOption[] = [];

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.loadOptionCache();
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
    this.localeSub = this.i18n.locale$.subscribe(() => {
      this.initQueryForm();
      this.initTable();
      this.dataList = this.mapRows(this.dataList);
      this.cdr.detectChanges();
    });
  }

  ngOnDestroy(): void {
    this.localeSub?.unsubscribe();
  }

  handleParamsChange(params: TerminalUserQueryFilters): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: TerminalUserQueryFilters): void {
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
    const req: TerminalUserQueryParams = {
      page: query?.pageIndex || this.tableConfig.pageIndex,
      size: query?.pageSize || this.tableConfig.pageSize,
      filters: this.searchParam
    };
    this.tableConfig = { ...this.tableConfig, loading: true };
    this.terminalUserService
      .query(req)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(res => {
        this.dataList = this.mapRows(res.items || []);
        this.tableConfig = { ...this.tableConfig, total: res.total, pageIndex: res.page, pageSize: res.size };
        this.cdr.detectChanges();
      });
  }

  add(): void {
    this.terminalUserService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(preAdd => {
        this.applyPreAddOptions(preAdd);
        const config = getTerminalUserAddFormConfig(
          this.validOptions as FormSelectOption[],
          this.monitorOptions as FormSelectOption[],
          this.leaderOptions as FormSelectOption[]
        );
        this.formModalService
          .openAdd(config)
          .pipe(
            switchMap(formValue => {
              const req = formValue as TerminalUserCreateRequest | undefined;
              if (!req) {
                throw new Error('FORM_CANCELLED');
              }
              return this.terminalUserService.checkAdd(String(req.userId || ''), String(req.terminalId || '')).pipe(
                switchMap(check => {
                  if (check.ajaxString === 'Y') {
                    throw new Error('用户号与终端号组合已存在');
                  }
                  return this.terminalUserService.create(req);
                })
              );
            }),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe({
            next: () => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }),
            error: err => {
              if (err?.message && err.message !== 'FORM_CANCELLED') {
                this.message.error(this.i18n.translate(err.message));
              }
            }
          });
      });
  }

  edit(id: string): void {
    forkJoin({
      preAdd: this.terminalUserService.preAdd(),
      detail: this.terminalUserService.preUpdate(id)
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(({ preAdd, detail }) => {
        this.applyPreAddOptions(preAdd);
        const config = getTerminalUserEditFormConfig(
          this.validOptions as FormSelectOption[],
          this.monitorOptions as FormSelectOption[],
          this.leaderOptions as FormSelectOption[]
        );
        this.formModalService
          .openEdit(config, detail as unknown as Record<string, NzSafeAny>)
          .pipe(
            switchMap(formValue => {
              const req = formValue as TerminalUserUpdateRequest | undefined;
              if (!req) {
                throw new Error('FORM_CANCELLED');
              }
              return this.terminalUserService.update(req);
            }),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe({
            next: () => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }),
            error: err => {
              if (err?.message && err.message !== 'FORM_CANCELLED') {
                this.message.error(this.i18n.translate(err.message));
              }
            }
          });
      });
  }

  delete(id: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除终端用户 {id}？', { id }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.terminalUserService
          .delete(id)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: false,
      defaultCollapsed: false,
      fields: [
        { field: 'userId', label: '用户号', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'terminalId', label: '终端号', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'positionId', label: '岗位ID', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'isValid', label: '是否有效', type: QueryFieldType.SELECT, options: this.validOptions, allowClear: true, placeholder: '请选择' }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '用户号', field: 'userId' },
        { title: '终端号', field: 'terminalId' },
        { title: '岗位ID', field: 'positionId' },
        { title: '是否有效', field: 'isValidLabel' },
        { title: '是否监控', field: 'isMonitorLabel' },
        { title: '是否主管', field: 'isLeaderLabel' },
        { title: '创建日期', field: 'createDatetime' },
        { title: '创建用户', field: 'createUser' },
        { title: '更新日期', field: 'updateDatetime' },
        { title: '更新用户', field: 'updateUser' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 180 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  private loadOptionCache(): void {
    this.terminalUserService
      .preAdd()
      .pipe(
        catchError(() => of(undefined)),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(preAdd => {
        if (preAdd) {
          this.applyPreAddOptions(preAdd);
          this.initQueryForm();
          this.cdr.detectChanges();
        }
      });
  }

  private applyPreAddOptions(preAdd: TerminalUserPreAddResponse): void {
    this.validOptions = this.toSelectOptions(preAdd.validOptions);
    this.monitorOptions = this.toSelectOptions(preAdd.monitorOptions);
    this.leaderOptions = this.toSelectOptions(preAdd.leaderOptions);
  }

  private toSelectOptions(options: TerminalUserOption[]): SelectOption[] {
    return (options || []).map(option => ({
      value: option.value,
      label: option.labelKey
    }));
  }

  private mapRows(rows: TerminalUserRow[]): TerminalUserRow[] {
    return (rows || []).map(row => ({
      ...row,
      isValidLabel: this.i18n.translate(this.getValidLabelKey(row.isValid)),
      isMonitorLabel: this.i18n.translate(this.getMonitorLabelKey(row.isMonitor)),
      isLeaderLabel: this.i18n.translate(this.getLeaderLabelKey(row.isLeader))
    }));
  }

  private getValidLabelKey(value?: string | null): string {
    return value === 'N' ? '无效' : '有效';
  }

  private getMonitorLabelKey(value?: string | null): string {
    return value === 'N' ? '不监控' : '监控';
  }

  private getLeaderLabelKey(value?: string | null): string {
    return value === 'N' ? '非主管' : '主管';
  }
}
