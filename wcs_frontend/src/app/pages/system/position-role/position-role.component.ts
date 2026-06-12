import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, ChangeDetectorRef, DestroyRef, TemplateRef, inject, viewChild, OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { PositionAssignedRole, PositionService } from '@app/pages/system/position/position.service';
import { I18nService } from '@core/services/common/i18n.service';
import { SearchCommonVO } from '@core/services/types';
import { SystemRole, SystemRoleService } from '@services/system/system-role.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';

import { PositionTreeComponent } from '../position-tree/position-tree.component';

@Component({
  selector: 'app-position-role',
  templateUrl: './position-role.component.html',
  styleUrls: ['./position-role.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzGridModule, NzButtonModule, NzInputModule, NzCardModule, PositionTreeComponent, DataListComponent, TranslatePipe]
})
export class PositionRoleComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly tableBtns = viewChild.required<TemplateRef<NzSafeAny>>('tableBtns');
  readonly addRolesTpl = viewChild.required<TemplateRef<NzSafeAny>>('addRolesTpl');

  selectedPositionId: string | null = null;

  tableConfig!: AntTableConfig;

  assignedRoles: Array<PositionAssignedRole & { id: string }> = [];

  addSearchParam: Partial<Pick<SystemRole, 'roleId' | 'roleName'>> = {};
  addTableConfig!: AntTableConfig;
  availableRoles: Array<SystemRole & { id: string }> = [];
  checkedRolesToAdd: Array<SystemRole & { id: string }> = [];

  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private positionService = inject(PositionService);
  private roleService = inject(SystemRoleService);
  private message = inject(NzMessageService);
  private modal = inject(NzModalService);
  private i18n = inject(I18nService);

  ngOnInit(): void {
    this.initTable();
    this.initAddTable();
  }

  onSelectPosition(positionId: string): void {
    this.selectedPositionId = positionId;
    this.assignedRoles = [];
    this.loadAssigned(positionId);
  }

  reloadTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    if (!this.selectedPositionId) {
      return;
    }
    this.loadAssigned(this.selectedPositionId);
  }

  openAddRolesDialog(): void {
    if (!this.selectedPositionId) {
      this.message.warning(this.i18n.translate('请先选择岗位'));
      return;
    }

    this.addSearchParam = {};
    this.availableRoles = [];
    this.checkedRolesToAdd = [];
    this.loadAvailableRoles();

    this.modal.create({
      nzTitle: this.i18n.translate('新增岗位角色 - {positionId}', { positionId: this.selectedPositionId }),
      nzContent: this.addRolesTpl(),
      nzMaskClosable: false,
      nzWidth: 900,
      nzOkText: this.i18n.translate('确认'),
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => this.submitAddRoles()
    });
  }

  submitAddRoles(): boolean {
    if (!this.selectedPositionId) {
      this.message.warning(this.i18n.translate('请先选择岗位'));
      return false;
    }

    const addingRoleIds = (this.checkedRolesToAdd || []).map(r => r.roleId).filter(Boolean);
    if (addingRoleIds.length === 0) {
      this.message.warning(this.i18n.translate('请至少选择一个角色'));
      return false;
    }

    const assignedRoleIds = (this.assignedRoles || []).map(r => r.roleId).filter(Boolean);
    const nextRoleIds = Array.from(new Set([...assignedRoleIds, ...addingRoleIds]));

    this.positionService
      .updateRoles(this.selectedPositionId, nextRoleIds)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.message.success(this.i18n.translate('新增成功'));
        this.loadAssigned(this.selectedPositionId!);
      });

    return true;
  }

  searchAvailableRoles(): void {
    this.loadAvailableRoles();
  }

  resetAvailableRoles(): void {
    this.addSearchParam = {};
    this.loadAvailableRoles();
  }

  onCheckedRolesChange(selected: NzSafeAny[]): void {
    this.checkedRolesToAdd = (selected || []) as Array<SystemRole & { id: string }>;
    this.cdr.detectChanges();
  }

  confirmDeleteRole(roleId: string): void {
    if (!this.selectedPositionId) {
      this.message.warning(this.i18n.translate('请先选择岗位'));
      return;
    }

    this.modal.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认从岗位 {positionId} 删除角色 {roleId} 吗？', { positionId: this.selectedPositionId, roleId }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        const nextRoleIds = (this.assignedRoles || []).map(r => r.roleId).filter(id => id && id !== roleId);

        this.positionService
          .updateRoles(this.selectedPositionId!, nextRoleIds)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => {
            this.message.success(this.i18n.translate('删除成功'));
            this.loadAssigned(this.selectedPositionId!);
          });
      }
    });
  }

  private loadAssigned(positionId: string): void {
    this.tableConfig = { ...this.tableConfig, loading: true };
    this.positionService
      .getRoles(positionId)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(list => {
        this.assignedRoles = (list || []).map(r => ({ ...r, id: r.roleId }));
        this.tableConfig = { ...this.tableConfig, total: this.assignedRoles.length, pageIndex: 1 };
        this.cdr.detectChanges();
      });
  }

  private loadAvailableRoles(): void {
    this.addTableConfig = { ...this.addTableConfig, loading: true };

    const req: SearchCommonVO<Partial<Pick<SystemRole, 'roleId' | 'roleName'>>> = {
      pageIndex: 1,
      pageSize: 1000,
      filters: this.addSearchParam
    };

    const assignedSet = new Set((this.assignedRoles || []).map(r => r.roleId));

    this.roleService
      .query(req)
      .pipe(
        finalize(() => {
          this.addTableConfig = { ...this.addTableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(page => {
        const list = (page?.list || []).filter(r => !assignedSet.has(r.roleId));
        this.availableRoles = list.map(r => ({ ...r, id: r.roleId }));

        this.checkedRolesToAdd = (this.checkedRolesToAdd || []).filter(r => !assignedSet.has(r.roleId));
        this.addTableConfig = { ...this.addTableConfig, total: this.availableRoles.length, pageIndex: 1 };
        this.cdr.detectChanges();
      });
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '角色ID', field: 'roleId' },
        { title: '角色名称', field: 'roleName' },
        { title: '角色英文名称', field: 'roleNameEn' },
        { title: '操作', tdTemplate: this.operationTpl() }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showPagination: false,
      showCheckbox: false,
      loading: false
    };
  }

  private initAddTable(): void {
    this.addTableConfig = {
      headers: [
        { title: '角色ID', field: 'roleId' },
        { title: '角色名称', field: 'roleName' },
        { title: '角色英文名称', field: 'roleNameEn' },
        { title: '角色描述', field: 'roleDesc' }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showPagination: false,
      showCheckbox: true,
      loading: false
    };
  }
}
