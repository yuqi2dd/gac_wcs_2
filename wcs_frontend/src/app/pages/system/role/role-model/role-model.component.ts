import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { SystemModel, SystemModelService } from '@app/pages/system-admin/model/model.service';
import { I18nService } from '@core/services/common/i18n.service';
import { SearchCommonVO } from '@core/services/types';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { RoleAssignedModel, RoleModelService } from './role-model.service';

@Component({
  selector: 'app-role-model',
  templateUrl: './role-model.component.html',
  styleUrls: ['./role-model.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzGridModule, NzButtonModule, NzInputModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class RoleModelComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly tableBtns = viewChild.required<TemplateRef<NzSafeAny>>('tableBtns');
  readonly addModelsTpl = viewChild.required<TemplateRef<NzSafeAny>>('addModelsTpl');

  roleId: string | null = null;

  queryFormConfig!: QueryFormConfig;
  searchParam: Partial<Pick<RoleAssignedModel, 'modelId' | 'modelName'>> = {};
  tableConfig!: AntTableConfig;
  assignedModels: Array<RoleAssignedModel & { id: string }> = [];
  assignedAllModels: Array<RoleAssignedModel & { id: string }> = [];
  assignedFilteredModels: Array<RoleAssignedModel & { id: string }> = [];

  addSearchParam: Partial<Pick<SystemModel, 'modelName'>> = {};
  addTableConfig!: AntTableConfig;
  availableModels: Array<SystemModel & { id: string }> = [];
  checkedModelsToAdd: Array<SystemModel & { id: string }> = [];

  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private roleModelService = inject(RoleModelService);
  private modelService = inject(SystemModelService);
  private message = inject(NzMessageService);
  private modal = inject(NzModalService);
  private i18n = inject(I18nService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.initAddTable();

    this.roleId = this.route.snapshot.paramMap.get('roleId');
    if (!this.roleId) {
      this.message.warning(this.i18n.translate('缺少角色ID，无法打开页面'));
      this.backToRoleList();
      return;
    }
    this.loadAssigned(this.roleId);
  }

  reloadTable(): void {
    if (!this.roleId) {
      return;
    }
    this.message.info(this.i18n.translate('刷新成功'));
    this.loadAssigned(this.roleId);
  }

  handlePageIndexChange(params: NzTableQueryParams): void {
    this.tableConfig = { ...this.tableConfig, pageIndex: params.pageIndex };
    this.updateAssignedPage();
  }

  handlePageSizeChange(size: number): void {
    this.tableConfig = { ...this.tableConfig, pageSize: size, pageIndex: 1 };
    this.updateAssignedPage();
  }

  handleParamsChange(params: Partial<Pick<RoleAssignedModel, 'modelId' | 'modelName'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: Partial<Pick<RoleAssignedModel, 'modelId' | 'modelName'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.applyAssignedFilter();
  }

  handleReset(): void {
    this.searchParam = {};
    this.applyAssignedFilter();
  }

  openAddModelsDialog(): void {
    if (!this.roleId) {
      return;
    }

    this.addSearchParam = {};
    this.availableModels = [];
    this.checkedModelsToAdd = [];
    this.loadAvailableModels();

    this.modal.create({
      nzTitle: this.i18n.translate('配置角色模块（{roleId}）', { roleId: this.roleId }),
      nzContent: this.addModelsTpl(),
      nzMaskClosable: false,
      nzWidth: 900,
      nzOkText: this.i18n.translate('确认'),
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => this.submitAddModels()
    });
  }

  submitAddModels(): boolean {
    if (!this.roleId) {
      return false;
    }

    const addingModelIds = (this.checkedModelsToAdd || []).map(r => r.modelId).filter(Boolean);
    if (addingModelIds.length === 0) {
      this.message.warning(this.i18n.translate('请至少选择一个模块'));
      return false;
    }

    const assignedModelIds = (this.assignedAllModels || []).map(r => r.modelId).filter(Boolean);
    const nextModelIds = Array.from(new Set([...assignedModelIds, ...addingModelIds]));

    this.roleModelService
      .updateModels(this.roleId, nextModelIds)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.message.success(this.i18n.translate('新增成功'));
        this.loadAssigned(this.roleId!);
      });

    return true;
  }

  searchAvailableModels(): void {
    this.loadAvailableModels();
  }

  resetAvailableModels(): void {
    this.addSearchParam = {};
    this.loadAvailableModels();
  }

  onCheckedModelsChange(selected: NzSafeAny[]): void {
    this.checkedModelsToAdd = (selected || []) as Array<SystemModel & { id: string }>;
    this.cdr.detectChanges();
  }

  confirmDeleteModel(modelId: string): void {
    if (!this.roleId) {
      return;
    }

    this.modal.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认从角色 {roleId} 移除模块 {modelId}？', { roleId: this.roleId, modelId }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        const nextModelIds = (this.assignedAllModels || []).map(r => r.modelId).filter(id => id && id !== modelId);

        this.roleModelService
          .updateModels(this.roleId!, nextModelIds)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => {
            this.message.success(this.i18n.translate('删除成功'));
            this.loadAssigned(this.roleId!);
          });
      }
    });
  }

  backToRoleList(): void {
    this.router.navigate(['/default/system/role-manager']);
  }

  private loadAssigned(roleId: string): void {
    this.tableConfig = { ...this.tableConfig, loading: true };
    this.roleModelService
      .getModels(roleId)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(list => {
        this.assignedAllModels = (list || []).map(r => ({ ...r, id: r.modelId }));
        this.applyAssignedFilter(false);
      });
  }

  private loadAvailableModels(): void {
    this.addTableConfig = { ...this.addTableConfig, loading: true };

    const req: SearchCommonVO<Partial<Pick<SystemModel, 'modelName'>>> = {
      pageIndex: 1,
      pageSize: 1000,
      filters: this.addSearchParam
    };

    const assignedSet = new Set((this.assignedAllModels || []).map(r => r.modelId));

    this.modelService
      .query(req)
      .pipe(
        finalize(() => {
          this.addTableConfig = { ...this.addTableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(page => {
        const list = (page.list || []).filter(r => !assignedSet.has(r.modelId));
        this.availableModels = list.map(r => ({ ...r, id: r.modelId }));
        this.addTableConfig = { ...this.addTableConfig, total: this.availableModels.length, pageIndex: 1 };
        this.cdr.detectChanges();
      });
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: false,
      defaultCollapsed: false,
      fields: [
        { field: 'modelId', label: '模块ID', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'modelName', label: '模块名称', type: QueryFieldType.INPUT, placeholder: '请输入' }
      ]
    };
  }

  private applyAssignedFilter(resetPage = true): void {
    const modelId = this.normalize(this.searchParam.modelId);
    const modelName = this.normalize(this.searchParam.modelName);
    this.assignedFilteredModels = (this.assignedAllModels || []).filter(item => {
      const idMatched = !modelId || this.normalize(item.modelId).includes(modelId);
      const nameMatched = !modelName || this.normalize(item.modelName).includes(modelName) || this.normalize(item.modelNameEng).includes(modelName);
      return idMatched && nameMatched;
    });

    const pageIndex = resetPage ? 1 : this.tableConfig.pageIndex;
    const maxPage = Math.max(1, Math.ceil(this.assignedFilteredModels.length / this.tableConfig.pageSize));
    this.tableConfig = {
      ...this.tableConfig,
      total: this.assignedFilteredModels.length,
      pageIndex: Math.min(pageIndex, maxPage)
    };
    this.updateAssignedPage();
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '模块名称(英)', field: 'modelNameEng' },
        { title: '模块名称', field: 'modelName' },
        { title: '模块ID', field: 'modelId' },
        { title: '操作', tdTemplate: this.operationTpl() }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  private updateAssignedPage(): void {
    const start = (this.tableConfig.pageIndex - 1) * this.tableConfig.pageSize;
    const end = start + this.tableConfig.pageSize;
    this.assignedModels = this.assignedFilteredModels.slice(start, end);
    this.cdr.detectChanges();
  }

  private normalize(value?: string | null): string {
    return (value || '').trim().toLowerCase();
  }

  private initAddTable(): void {
    this.addTableConfig = {
      headers: [
        { title: '模块名称(英)', field: 'modelNameEng' },
        { title: '模块名称', field: 'modelName' },
        { title: '模块ID', field: 'modelId' }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: true,
      loading: false
    };
  }
}
