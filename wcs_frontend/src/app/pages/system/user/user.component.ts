import { CommonModule } from '@angular/common';
import { Component, OnInit, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, DestroyRef, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { ActionCode } from '@app/config/actionCode';
import { LegacyUser, UserService } from '@app/pages/system/user/user.service';
import { I18nService } from '@core/services/common/i18n.service';
import { SearchCommonVO } from '@core/services/types';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFormConfig, QueryFieldType } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzWaveModule } from 'ng-zorro-antd/core/wave';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getUserAddFormConfig, getUserEditFormConfig, getUserViewFormConfig } from './user-form.config';

interface UserPositionDto {
  positionId: string;
  positionName?: string | null;
  positionNameEn?: string | null;
}

interface UserRoleDto {
  roleId: string;
  roleName?: string | null;
  roleNameEn?: string | null;
}

interface SearchParam {
  userId: string;
  employeeNum: string;
  userNameCn: string;
  phoneNum: string;
}

@Component({
  selector: 'app-user',
  templateUrl: './user.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, NzWaveModule, NzIconModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class UserComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly userPositionsTpl = viewChild.required<TemplateRef<NzSafeAny>>('userPositionsTpl');
  readonly userRolesTpl = viewChild.required<TemplateRef<NzSafeAny>>('userRolesTpl');

  queryFormConfig!: QueryFormConfig;
  searchParam: Partial<SearchParam> = {};
  tableConfig!: AntTableConfig;
  dataList: LegacyUser[] = [];
  userPositionsTableConfig!: AntTableConfig;
  userRolesTableConfig!: AntTableConfig;
  userPositions: Array<UserPositionDto & { id: string }> = [];
  userRoles: Array<UserRoleDto & { id: string }> = [];
  ActionCode = ActionCode;
  destroyRef = inject(DestroyRef);

  private userService = inject(UserService);
  private modalSrv = inject(NzModalService);
  private formModalService = inject(FormModalService);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.initUserPositionsTable();
    this.initUserRolesTable();
  }

  handleParamsChange(params: Partial<SearchParam>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: Partial<SearchParam>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  changePageSize(size: number): void {
    this.tableConfig.pageSize = size;
    this.getDataList({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  getDataList(query?: NzTableQueryParams): void {
    this.tableConfig.loading = true;
    const req: SearchCommonVO<NzSafeAny> = {
      pageSize: this.tableConfig.pageSize!,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex!,
      filters: this.searchParam
    };

    this.userService
      .query(req)
      .pipe(
        finalize(() => {
          this.tableLoading(false);
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(data => {
        const { list, total, pageIndex } = data;
        this.dataList = [...list];
        this.tableConfig.total = total!;
        this.tableConfig.pageIndex = pageIndex!;
        this.tableLoading(false);
      });
  }

  tableChangeDectction(): void {
    this.dataList = [...this.dataList];
    this.cdr.detectChanges();
  }

  tableLoading(isLoading: boolean): void {
    this.tableConfig.loading = isLoading;
    this.tableChangeDectction();
  }

  add(): void {
    const config = getUserAddFormConfig();

    this.formModalService
      .openAdd(config)
      .pipe(
        finalize(() => {
          this.tableLoading(false);
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(formValue => {
        if (!formValue) {
          return;
        }
        this.tableLoading(true);
        this.userService
          .create(formValue)
          .pipe(
            finalize(() => {
              this.tableLoading(false);
            }),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      });
  }

  view(userId: string): void {
    this.userService
      .getDetail(userId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const cfg = getUserViewFormConfig();
        cfg.initialData = this.coerceUserDates({ ...detail } as Record<string, NzSafeAny>);
        this.formModalService.open(cfg).subscribe();
      });
  }

  viewPositions(userId: string): void {
    this.userPositionsTableConfig = { ...this.userPositionsTableConfig, loading: true };
    this.userService
      .getPositions(userId)
      .pipe(
        finalize(() => {
          this.userPositionsTableConfig = { ...this.userPositionsTableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(list => {
        this.userPositions = (list || []).map(p => ({ ...p, id: p.positionId }));
        this.userPositionsTableConfig = { ...this.userPositionsTableConfig, total: this.userPositions.length, pageIndex: 1 };
        this.cdr.detectChanges();
        this.modalSrv.create({
          nzTitle: this.i18n.translate('用户岗位 - {userId}', { userId }),
          nzContent: this.userPositionsTpl(),
          nzFooter: null,
          nzMaskClosable: true,
          nzWidth: 520
        });
      });
  }

  viewRoles(userId: string): void {
    this.userRolesTableConfig = { ...this.userRolesTableConfig, loading: true };
    this.userService
      .getRoles(userId)
      .pipe(
        finalize(() => {
          this.userRolesTableConfig = { ...this.userRolesTableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(list => {
        this.userRoles = (list || []).map(r => ({ ...r, id: r.roleId }));
        this.userRolesTableConfig = { ...this.userRolesTableConfig, total: this.userRoles.length, pageIndex: 1 };
        this.cdr.detectChanges();
        this.modalSrv.create({
          nzTitle: this.i18n.translate('用户角色 - {userId}', { userId }),
          nzContent: this.userRolesTpl(),
          nzFooter: null,
          nzMaskClosable: true,
          nzWidth: 520
        });
      });
  }

  edit(userId: string): void {
    this.userService
      .getDetail(userId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const config = getUserEditFormConfig();
        const initialData = this.coerceUserDates({ ...detail } as Record<string, NzSafeAny>);

        this.formModalService
          .openEdit(config, initialData)
          .pipe(
            finalize(() => {
              this.tableLoading(false);
            }),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.tableLoading(true);
            this.userService
              .update(userId, formValue)
              .pipe(
                finalize(() => {
                  this.tableLoading(false);
                }),
                takeUntilDestroyed(this.destroyRef)
              )
              .subscribe(() => this.getDataList());
          });
      });
  }

  delete(userId: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除用户 {userId} 吗？', { userId }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.tableLoading(true);
        this.userService
          .delete(userId)
          .pipe(
            finalize(() => {
              this.tableLoading(false);
            }),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe(() => {
            this.message.success(this.i18n.translate('删除成功'));
            this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
          });
      }
    });
  }

  reloadTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    this.getDataList();
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        { field: 'userId', label: '用户名', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'employeeNum', label: '员工编号', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'userNameCn', label: '中文姓名', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'phoneNum', label: '电话', type: QueryFieldType.INPUT, placeholder: '请输入', isCollapsible: true }
      ]
    };
  }

  private coerceUserDates(detail: Record<string, NzSafeAny>): Record<string, NzSafeAny> {
    const dateKeys = ['joinDate', 'dimissionDate', 'pwdDteS', 'pwdDteE'];
    const out: Record<string, NzSafeAny> = { ...detail };

    for (const key of dateKeys) {
      const value = out[key];
      if (!value) {
        continue;
      }
      if (value instanceof Date) {
        continue;
      }
      const date = new Date(value);
      if (!isNaN(date.getTime())) {
        out[key] = date;
      }
    }

    // 登录时段字段需要保持 number，避免 nz-input-number 接收到 Date 或非数字字符串。
    for (const key of ['loginS', 'loginE']) {
      const value = out[key];
      if (value === null || value === undefined || value === '') {
        out[key] = null;
        continue;
      }
      if (typeof value === 'number') {
        out[key] = Number.isFinite(value) ? value : null;
        continue;
      }
      if (typeof value === 'string') {
        const num = Number(value);
        out[key] = Number.isFinite(num) ? num : null;
        continue;
      }
      // 保持原值，避免误转成 Date 破坏 nz-input-number。
    }
    return out;
  }

  private formatYmd(value: NzSafeAny): string {
    if (!value) return '-';
    const date = value instanceof Date ? value : new Date(value);
    if (isNaN(date.getTime())) return String(value);
    const yyyy = date.getFullYear();
    const mm = String(date.getMonth() + 1).padStart(2, '0');
    const dd = String(date.getDate()).padStart(2, '0');
    return `${yyyy}-${mm}-${dd}`;
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '操作', tdTemplate: this.operationTpl(), width: 300, fixed: false, fixedDir: 'right' },
        { title: '用户名', field: 'userId' },
        { title: '员工编号', field: 'employeeNum' },
        { title: '中文姓名', field: 'userNameCn' },
        { title: '英文姓名', field: 'userNameEn' },
        { title: '起始登陆时间', field: 'loginS' },
        { title: '最终登陆时间', field: 'loginE' },
        { title: '密码有效期开始', field: 'pwdDteS', formatter: v => this.formatYmd(v) },
        { title: '密码有效期结束', field: 'pwdDteE', formatter: v => this.formatYmd(v) },
        {
          title: '停用状态',
          field: 'haltCode',
          formatter: v => {
            if (v === 'Y') return this.i18n.translate('停用');
            if (v === 'N') return this.i18n.translate('启用');
            return v ?? '-';
          }
        }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      xScroll: 1680,
      loading: false
    };
  }

  private initUserPositionsTable(): void {
    this.userPositionsTableConfig = {
      headers: [
        { title: '岗位ID', field: 'positionId' },
        { title: '岗位名称', field: 'positionName' }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 200,
      showPagination: false,
      showCheckbox: false,
      loading: false
    };
  }

  private initUserRolesTable(): void {
    this.userRolesTableConfig = {
      headers: [
        { title: '角色ID', field: 'roleId' },
        { title: '角色名称', field: 'roleName' }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 200,
      showPagination: false,
      showCheckbox: false,
      loading: false
    };
  }
}
