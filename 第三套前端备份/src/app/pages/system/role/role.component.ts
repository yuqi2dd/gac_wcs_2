import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, TemplateRef, inject, viewChild, OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { ActionCode } from '@app/config/actionCode';
import { I18nService } from '@core/services/common/i18n.service';
import { SearchCommonVO } from '@core/services/types';
import { SystemRole, SystemRoleService } from '@services/system/system-role.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFormConfig, QueryFieldType } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getRoleAddFormConfig, getRoleEditFormConfig, getRoleViewFormConfig } from './role-form';

@Component({
  selector: 'app-role',
  templateUrl: './role.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class RoleComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  queryFormConfig!: QueryFormConfig;
  searchParam: Partial<Pick<SystemRole, 'roleId' | 'roleName'>> = {};
  tableConfig!: AntTableConfig;
  dataList: Array<SystemRole & { id: string }> = [];

  ActionCode = ActionCode;

  private destroyRef = inject(DestroyRef);
  private roleService = inject(SystemRoleService);
  private formModalService = inject(FormModalService);
  private modalSrv = inject(NzModalService);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);
  private router = inject(Router);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
  }

  handleParamsChange(params: Partial<Pick<SystemRole, 'roleId' | 'roleName'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: Partial<Pick<SystemRole, 'roleId' | 'roleName'>>): void {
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
    const req: SearchCommonVO<NzSafeAny> = {
      pageSize: this.tableConfig.pageSize,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      filters: this.searchParam
    };

    this.roleService
      .query(req)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(page => {
        this.dataList = (page.list || []).map(r => ({ ...r, id: r.roleId }));
        this.tableConfig = { ...this.tableConfig, total: page.total, pageIndex: page.pageIndex };
        this.cdr.detectChanges();
      });
  }

  add(): void {
    const config = getRoleAddFormConfig();
    this.formModalService
      .openAdd(config)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(formValue => {
        if (!formValue) {
          return;
        }
        this.roleService
          .create(formValue)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      });
  }

  view(roleId: string): void {
    this.roleService
      .getDetail(roleId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const cfg = getRoleViewFormConfig();
        cfg.initialData = { ...detail } as Record<string, NzSafeAny>;
        this.formModalService.open(cfg).subscribe();
      });
  }

  edit(roleId: string): void {
    this.roleService
      .getDetail(roleId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const config = getRoleEditFormConfig();
        const initialData: Record<string, NzSafeAny> = { ...detail };
        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.roleService
              .update(roleId, formValue)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(roleId: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除角色 {roleId} 吗？', { roleId }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.roleService
          .delete(roleId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  openRoleModels(roleId: string): void {
    this.router.navigate(['/default/system/role-model', roleId]);
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        { field: 'roleId', label: '角色ID', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'roleName', label: '角色名称', type: QueryFieldType.INPUT, placeholder: '请输入' }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '角色ID', field: 'roleId' },
        { title: '角色名称', field: 'roleName' },
        { title: '角色英文名称', field: 'roleNameEn' },
        { title: '角色描述', field: 'roleDesc' },
        { title: '角色英文描述', field: 'roleDescEn' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 270 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }
}
