import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, DestroyRef, inject, viewChild, TemplateRef, ChangeDetectorRef, OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs/operators';

import { PositionCreateRequest, PositionDetail, PositionService, PositionTreeNode, PositionUpdateRequest } from '@app/pages/system/position/position.service';
import { PositionTreeComponent } from '@app/pages/system/position-tree/position-tree.component';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalModule, NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getPositionAddFormConfig, getPositionEditFormConfig } from './position-form.config';

/**
 * 岗位管理页面，负责岗位树选择、当前岗位详情展示和子岗位新增、编辑、删除。
 */
@Component({
  selector: 'app-position',
  templateUrl: './position.component.html',
  styleUrls: ['./position.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, NzGridModule, NzCardModule, NzButtonModule, NzModalModule, PositionTreeComponent, DataListComponent, TranslatePipe]
})
export class PositionComponent implements OnInit {
  readonly currentOperationTpl = viewChild.required<TemplateRef<NzSafeAny>>('currentOperationTpl');
  readonly childOperationTpl = viewChild.required<TemplateRef<NzSafeAny>>('childOperationTpl');
  readonly positionTree = viewChild.required(PositionTreeComponent);

  loading = false;
  selectedPositionId: string | null = null;

  currentTableConfig!: AntTableConfig;
  currentDataList: Array<{
    positionId: string;
    positionName: string;
    positionNameEn: string | null;
    positionDesc: string | null;
    isOutsource: string;
  }> = [];

  childTableConfig!: AntTableConfig;
  childFilters: Partial<{}> = {};
  childDataList: Array<{
    id: string;
    positionId: string;
    positionName: string;
    positionNameEn: string | null;
    positionDesc: string | null;
    isOutsource: string;
  }> = [];

  private allPositions: PositionTreeNode[] = [];

  private destroyRef = inject(DestroyRef);
  private positionService = inject(PositionService);
  private message = inject(NzMessageService);
  private cdr = inject(ChangeDetectorRef);
  private formModalService = inject(FormModalService);
  private modal = inject(NzModalService);
  private i18n = inject(I18nService);

  ngOnInit(): void {
    this.initCurrentTable();
    this.initChildTable();
  }

  /**
   * 切换左侧岗位树选中项，并刷新当前岗位详情和子岗位分页。
   */
  onSelectPosition(positionId: string): void {
    this.selectedPositionId = positionId;
    this.loadDetail(positionId);
    this.applyChildPage(1);
  }

  /**
   * 左侧岗位树刷新后同步本页缓存的扁平岗位列表。
   */
  onTreeDataChange(list: PositionTreeNode[]): void {
    this.allPositions = list || [];
    this.childTableConfig = { ...this.childTableConfig, loading: false };
    this.applyChildPage(this.childTableConfig?.pageIndex || 1);
  }

  /**
   * 在当前选中岗位下创建子岗位，成功后保持父岗位选中并刷新树和子列表。
   */
  createChild(): void {
    if (!this.selectedPositionId) {
      this.message.warning(this.i18n.translate('请先选择父岗位'));
      return;
    }

    const parentPositionId = this.selectedPositionId;

    const config = getPositionAddFormConfig({ parentPositionId: this.selectedPositionId, lockParent: true });
    this.formModalService
      .openAdd(config)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(formValue => {
        if (!formValue) {
          return;
        }

        const req = formValue as PositionCreateRequest;
        this.loading = true;
        this.positionService
          .create(req)
          .pipe(
            finalize(() => {
              this.loading = false;
              this.cdr.detectChanges();
            }),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe(() => {
            this.message.success(this.i18n.translate('新增成功'));
            // 新增子岗位后：保持当前选中的上级岗位不变，仅刷新树与子岗位列表。
            this.selectedPositionId = parentPositionId;
            this.loadDetail(parentPositionId);
            this.reloadTree();
            this.applyChildPage(1);
          });
      });
  }

  /**
   * 编辑当前选中岗位，成功后刷新详情、岗位树和子岗位分页。
   */
  edit(): void {
    if (!this.selectedPositionId) {
      this.message.warning(this.i18n.translate('请先选择岗位'));
      return;
    }

    this.positionService
      .getDetail(this.selectedPositionId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((detail: PositionDetail) => {
        const config = getPositionEditFormConfig();

        const initialData: Record<string, NzSafeAny> = { ...detail };

        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }

            const fv = (formValue ?? {}) as Record<string, NzSafeAny>;
            const rawOutsource = fv['isOutsource'];
            const isOutsource: 'Y' | 'N' = rawOutsource === 'Y' || rawOutsource === 'N' ? rawOutsource : 'N';

            const req: PositionUpdateRequest = {
              positionName: String(fv['positionName'] ?? ''),
              positionNameEn: fv['positionNameEn'] ? String(fv['positionNameEn']) : null,
              positionDesc: fv['positionDesc'] ? String(fv['positionDesc']) : null,
              parentPositionId: String(fv['parentPositionId'] ?? ''),
              isOutsource
            };

            this.loading = true;
            this.positionService
              .update(this.selectedPositionId!, req)
              .pipe(
                finalize(() => {
                  this.loading = false;
                  this.cdr.detectChanges();
                }),
                takeUntilDestroyed(this.destroyRef)
              )
              .subscribe(() => {
                this.message.success(this.i18n.translate('保存成功'));
                this.loadDetail(this.selectedPositionId!);
                this.reloadTree();
                this.applyChildPage(this.childTableConfig.pageIndex);
              });
          });
      });
  }

  /**
   * 删除子岗位，成功后刷新岗位树和当前子岗位分页。
   */
  deleteChild(positionId: string): void {
    this.modal.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除岗位 {positionId} 吗？', { positionId }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.loading = true;
        this.positionService
          .delete(positionId)
          .pipe(
            finalize(() => {
              this.loading = false;
              this.cdr.detectChanges();
            }),
            takeUntilDestroyed(this.destroyRef)
          )
          .subscribe(() => {
            this.message.success(this.i18n.translate('删除成功'));
            this.reloadTree();
            this.applyChildPage(this.childTableConfig.pageIndex);
          });
      }
    });
  }

  /**
   * 加载当前选中岗位详情并映射为详情表格的一行数据。
   */
  private loadDetail(positionId: string): void {
    this.loading = true;
    this.positionService
      .getDetail(positionId)
      .pipe(
        finalize(() => {
          this.loading = false;
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(detail => {
        this.currentDataList = [
          {
            positionId: detail.positionId,
            positionName: detail.positionName,
            positionNameEn: detail.positionNameEn ?? null,
            positionDesc: detail.positionDesc ?? null,
            isOutsource: detail.isOutsource === 'Y' ? this.i18n.translate('是') : this.i18n.translate('否')
          }
        ];
        this.cdr.detectChanges();
      });
  }

  private reloadTree(): void {
    // 左侧树组件自己维护数据；这里同时刷新本页缓存的 flat 数据用于子岗位列表。
    try {
      this.positionTree()?.reload();
    } catch {
      // ignore
    }
    this.childTableConfig = { ...this.childTableConfig, loading: true };
  }

  private loadPositionTreeFlat(): void {
    this.reloadTree();
    // DataList/AntTable 使用 OnPush + InputSignal，直接 mutate 子属性可能不会触发表格刷新。
    // 这里用不可变更新替换引用，确保 loading 状态能正确结束。
  }

  changeChildPageSize(size: number): void {
    this.childTableConfig = { ...this.childTableConfig, pageSize: size };
    this.applyChildPage(1);
  }

  getChildList(params: NzTableQueryParams): void {
    this.applyChildPage(params.pageIndex ?? this.childTableConfig.pageIndex);
  }

  reloadChildList(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    this.loadPositionTreeFlat();
  }

  /**
   * 按当前选中岗位从扁平岗位树中过滤子岗位，并维护分页状态。
   */
  private applyChildPage(pageIndex: number): void {
    if (!this.selectedPositionId) {
      this.childTableConfig = { ...this.childTableConfig, total: 0, pageIndex: 1 };
      this.childDataList = [];
      this.currentDataList = [];
      this.cdr.detectChanges();
      return;
    }

    const children = (this.allPositions || []).filter(item => item.parentId === this.selectedPositionId);
    const pageSize = this.childTableConfig.pageSize;
    const total = children.length;
    const safePageIndex = Math.max(1, pageIndex || 1);
    const start = (safePageIndex - 1) * pageSize;
    const end = start + pageSize;

    this.childTableConfig = { ...this.childTableConfig, total, pageIndex: safePageIndex };
    this.childDataList = children.slice(start, end).map(n => ({
      id: n.id,
      positionId: n.id,
      positionName: n.name,
      positionNameEn: n.nameEn ?? null,
      positionDesc: n.desc ?? null,
      isOutsource: n.isOutsource === 'Y' ? this.i18n.translate('是') : this.i18n.translate('否')
    }));
    this.cdr.detectChanges();
  }

  private initCurrentTable(): void {
    this.currentTableConfig = {
      headers: [
        { title: '操作', tdTemplate: this.currentOperationTpl(), width: 100, fixed: false, fixedDir: 'right' },
        { title: '岗位ID', field: 'positionId', width: 140 },
        { title: '岗位名称', field: 'positionName', width: 180 },
        { title: '岗位英文名称', field: 'positionNameEn', width: 180 },
        { title: '岗位描述', field: 'positionDesc', width: 220 },
        { title: '是否外包', field: 'isOutsource', width: 160 }
      ],
      total: 1,
      pageIndex: 1,
      pageSize: 10,
      showPagination: false,
      loading: false
    };
  }

  private initChildTable(): void {
    this.childTableConfig = {
      headers: [
        { title: '操作', tdTemplate: this.childOperationTpl(), width: 100, fixed: false, fixedDir: 'right' },
        { title: '岗位ID', field: 'positionId', width: 140 },
        { title: '岗位名称', field: 'positionName', width: 180 },
        { title: '岗位英文名称', field: 'positionNameEn', width: 180 },
        { title: '岗位描述', field: 'positionDesc', width: 220 },
        { title: '是否外包', field: 'isOutsource', width: 160 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      loading: false,
      showPagination: false
    };
  }
}
