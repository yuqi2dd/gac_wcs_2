import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, ChangeDetectorRef, DestroyRef, TemplateRef, inject, viewChild, OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { PositionAssignedUser, PositionService } from '@app/pages/system/position/position.service';
import { LegacyUser, UserService } from '@app/pages/system/user/user.service';
import { I18nService } from '@core/services/common/i18n.service';
import { SearchCommonVO } from '@core/services/types';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzInputNumberModule } from 'ng-zorro-antd/input-number';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';

import { PositionTreeComponent } from '../position-tree/position-tree.component';

@Component({
  selector: 'app-position-user',
  templateUrl: './position-user.component.html',
  styleUrls: ['./position-user.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzGridModule, NzButtonModule, NzInputNumberModule, NzInputModule, NzCardModule, PositionTreeComponent, DataListComponent, TranslatePipe]
})
export class PositionUserComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly tableBtns = viewChild.required<TemplateRef<NzSafeAny>>('tableBtns');
  readonly addUsersTpl = viewChild.required<TemplateRef<NzSafeAny>>('addUsersTpl');
  readonly editPowerTpl = viewChild.required<TemplateRef<NzSafeAny>>('editPowerTpl');

  selectedPositionId: string | null = null;
  tableConfig!: AntTableConfig;

  assignedUsers: Array<PositionAssignedUser & { id: string }> = [];

  addSearchParam: Partial<LegacyUser> = {};
  addTableConfig!: AntTableConfig;
  availableUsers: Array<LegacyUser & { id: string }> = [];
  checkedUsersToAdd: Array<LegacyUser & { id: string }> = [];

  editingUserId: string | null = null;
  editingPower: number | null = null;

  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private positionService = inject(PositionService);
  private userService = inject(UserService);
  private message = inject(NzMessageService);
  private modal = inject(NzModalService);
  private i18n = inject(I18nService);

  ngOnInit(): void {
    this.initTable();
    this.initAddTable();
  }

  onSelectPosition(positionId: string): void {
    this.selectedPositionId = positionId;
    this.assignedUsers = [];
    this.loadAssigned(positionId);
  }

  reloadTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    if (!this.selectedPositionId) {
      return;
    }
    this.loadAssigned(this.selectedPositionId);
  }

  openAddUsersDialog(): void {
    if (!this.selectedPositionId) {
      this.message.warning(this.i18n.translate('请先选择岗位'));
      return;
    }

    this.addSearchParam = {};
    this.availableUsers = [];
    this.checkedUsersToAdd = [];

    this.loadAvailableUsers();

    this.modal.create({
      nzTitle: this.i18n.translate('新增岗位用户 - {positionId}', { positionId: this.selectedPositionId }),
      nzContent: this.addUsersTpl(),
      nzMaskClosable: false,
      nzWidth: 900,
      nzOkText: this.i18n.translate('确认'),
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => this.submitAddUsers()
    });
  }

  submitAddUsers(): boolean {
    if (!this.selectedPositionId) {
      this.message.warning(this.i18n.translate('请先选择岗位'));
      return false;
    }

    const userIds = (this.checkedUsersToAdd || []).map(u => u.userId).filter(Boolean);
    if (userIds.length === 0) {
      this.message.warning(this.i18n.translate('请至少选择一个用户'));
      return false;
    }

    this.positionService
      .addUsers(this.selectedPositionId, userIds)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.message.success(this.i18n.translate('新增成功'));
        this.loadAssigned(this.selectedPositionId!);
      });

    return true;
  }

  searchAvailableUsers(): void {
    this.loadAvailableUsers();
  }

  resetAvailableUsers(): void {
    this.addSearchParam = {};
    this.loadAvailableUsers();
  }

  onCheckedUsersChange(selected: NzSafeAny[]): void {
    this.checkedUsersToAdd = (selected || []) as Array<LegacyUser & { id: string }>;
    this.cdr.detectChanges();
  }

  confirmDeleteUser(userId: string): void {
    if (!this.selectedPositionId) {
      this.message.warning(this.i18n.translate('请先选择岗位'));
      return;
    }

    this.modal.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认从岗位 {positionId} 删除用户 {userId} 吗？', { positionId: this.selectedPositionId, userId }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.positionService
          .deleteUser(this.selectedPositionId!, userId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => {
            this.message.success(this.i18n.translate('删除成功'));
            this.loadAssigned(this.selectedPositionId!);
          });
      }
    });
  }

  openEditPowerDialog(row: PositionAssignedUser): void {
    if (!this.selectedPositionId) {
      this.message.warning(this.i18n.translate('请先选择岗位'));
      return;
    }

    this.editingUserId = row.userId;
    this.editingPower = row.power ?? 1;

    this.modal.create({
      nzTitle: this.i18n.translate('修改权重 - {userId}', { userId: row.userId }),
      nzContent: this.editPowerTpl(),
      nzMaskClosable: false,
      nzWidth: 420,
      nzOkText: this.i18n.translate('确认'),
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => this.submitEditPower()
    });
  }

  submitEditPower(): boolean {
    if (!this.selectedPositionId) {
      this.message.warning(this.i18n.translate('请先选择岗位'));
      return false;
    }
    if (!this.editingUserId) {
      this.message.warning(this.i18n.translate('请先选择用户'));
      return false;
    }

    const power = Number(this.editingPower);
    if (!Number.isFinite(power) || power < 0) {
      this.message.warning(this.i18n.translate('权重必须为非负数'));
      return false;
    }

    this.positionService
      .updateUserPower(this.selectedPositionId, this.editingUserId, power)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.message.success(this.i18n.translate('修改成功'));
        this.loadAssigned(this.selectedPositionId!);
      });

    return true;
  }

  private loadAssigned(positionId: string): void {
    this.tableConfig = { ...this.tableConfig, loading: true };
    this.positionService
      .getUsers(positionId)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(list => {
        this.assignedUsers = (list || []).map(u => ({ ...u, id: u.userId }));
        this.tableConfig = { ...this.tableConfig, total: this.assignedUsers.length, pageIndex: 1 };
        this.cdr.detectChanges();
      });
  }

  private loadAvailableUsers(): void {
    // 仅用于“新增分配”弹窗：展示未分配的用户列表
    this.addTableConfig = { ...this.addTableConfig, loading: true };

    const req: SearchCommonVO<NzSafeAny> = {
      pageIndex: 1,
      pageSize: 1000,
      filters: this.addSearchParam
    };

    const assignedSet = new Set((this.assignedUsers || []).map(u => u.userId));

    this.userService
      .query(req)
      .pipe(
        finalize(() => {
          this.addTableConfig = { ...this.addTableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(data => {
        const list = (data?.list || []).filter(u => !assignedSet.has(u.userId));
        this.availableUsers = list.map(u => ({ ...u, id: u.userId }));

        // 把已分配/不存在的选中项剔除，避免提交脏数据
        this.checkedUsersToAdd = (this.checkedUsersToAdd || []).filter(u => !assignedSet.has(u.userId));

        this.addTableConfig = { ...this.addTableConfig, total: this.availableUsers.length, pageIndex: 1 };
        this.cdr.detectChanges();
      });
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '用户名', field: 'userId' },
        { title: '中文姓名', field: 'userNameCn' },
        { title: '英文姓名', field: 'userNameEn' },
        { title: '权重', field: 'power' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 250 }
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
        { title: '用户名', field: 'userId' },
        { title: '中文姓名', field: 'userNameCn' },
        { title: '英文姓名', field: 'userNameEn' }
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
