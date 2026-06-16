import { ArrayDataSource, SelectionModel } from '@angular/cdk/collections';
import { FlatTreeControl } from '@angular/cdk/tree';
import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzHighlightModule } from 'ng-zorro-antd/core/highlight';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzInputNumberModule } from 'ng-zorro-antd/input-number';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzTreeViewModule } from 'ng-zorro-antd/tree-view';

import { getCategoryPositionEditFormConfig } from './category-position-form';
import { CategoryPositionCandidate, CategoryPositionDetail, CategoryPositionItem, CategoryPositionService, TaskCategoryOption } from './category-position.service';

interface CategoryFlatNode {
  id: string;
  name: string;
  level: number;
  expandable: boolean;
}

@Component({
  selector: 'app-category-position',
  templateUrl: './category-position.component.html',
  styleUrls: ['./category-position.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    FormsModule,
    NzGridModule,
    NzCardModule,
    NzButtonModule,
    NzSelectModule,
    NzInputNumberModule,
    NzInputModule,
    NzIconModule,
    NzTreeViewModule,
    NzHighlightModule,
    DataListComponent,
    TranslatePipe
  ]
})
export class CategoryPositionComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly tableBtns = viewChild.required<TemplateRef<NzSafeAny>>('tableBtns');
  readonly addTpl = viewChild.required<TemplateRef<NzSafeAny>>('addTpl');

  readonly treeControl = new FlatTreeControl<CategoryFlatNode>(
    node => node.level,
    node => node.expandable
  );
  treeDataSource = new ArrayDataSource<CategoryFlatNode>([]);
  readonly treeSelection = new SelectionModel<CategoryFlatNode>(false);
  categorySearchValue = '';

  taskCategories: TaskCategoryOption[] = [];
  selectedTaskCategoryId: string | null = null;

  tableConfig!: AntTableConfig;
  tableData: Array<CategoryPositionItem & { id: string }> = [];

  addCandidates: CategoryPositionCandidate[] = [];
  addPositionId: string | null = null;
  addPower: number | null = null;

  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private service = inject(CategoryPositionService);
  private message = inject(NzMessageService);
  private modal = inject(NzModalService);
  private i18n = inject(I18nService);
  private formModalService = inject(FormModalService);

  ngOnInit(): void {
    this.initTable();
    this.loadCategories();
  }

  onSelectTaskCategory(taskCategoryId: string): void {
    this.selectedTaskCategoryId = taskCategoryId;
    this.selectTreeNode(taskCategoryId);
    this.loadList(taskCategoryId);
  }

  onCategorySearch(value: string): void {
    this.categorySearchValue = value || '';
    this.refreshTreeNodes();
  }

  onClickTreeNode(node: CategoryFlatNode): void {
    this.onSelectTaskCategory(node.id);
  }

  reloadTable(): void {
    if (!this.selectedTaskCategoryId) {
      return;
    }
    this.message.info(this.i18n.translate('刷新成功'));
    this.loadList(this.selectedTaskCategoryId);
  }

  openAddDialog(): void {
    if (!this.selectedTaskCategoryId) {
      this.message.warning(this.i18n.translate('请先选择任务队列'));
      return;
    }

    this.addPositionId = null;
    this.addPower = null;
    this.addCandidates = [];

    this.service
      .preAdd(this.selectedTaskCategoryId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(data => {
        this.addCandidates = data?.candidates || [];
        this.cdr.detectChanges();

        this.modal.create({
          nzTitle: this.i18n.translate('新增队列岗位权重'),
          nzContent: this.addTpl(),
          nzMaskClosable: false,
          nzOkText: this.i18n.translate('确认'),
          nzCancelText: this.i18n.translate('取消'),
          nzOnOk: () => this.submitAdd()
        });
      });
  }

  submitAdd(): boolean {
    if (!this.selectedTaskCategoryId) {
      return false;
    }
    if (!this.addPositionId) {
      this.message.warning(this.i18n.translate('请选择岗位'));
      return false;
    }
    if (!this.validPower(this.addPower)) {
      this.message.warning(this.i18n.translate('权重必须为 0-999 的整数'));
      return false;
    }

    this.service
      .create({
        taskCategoryId: this.selectedTaskCategoryId,
        positionId: this.addPositionId,
        power: Number(this.addPower)
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.loadList(this.selectedTaskCategoryId!));

    return true;
  }

  openEditDialog(row: CategoryPositionItem): void {
    this.service
      .detail(row.taskCategoryId, row.positionId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((detail: CategoryPositionDetail) => {
        const config = getCategoryPositionEditFormConfig();
        const initialData: Record<string, NzSafeAny> = {
          taskCategoryId: detail.taskCategoryId,
          positionId: detail.positionId,
          power: detail.power
        };

        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }

            const power = Number(formValue['power']);
            if (!this.validPower(power)) {
              this.message.warning(this.i18n.translate('权重必须为 0-999 的整数'));
              return;
            }

            this.service
              .update(detail.taskCategoryId, detail.positionId, { power })
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => {
                if (this.selectedTaskCategoryId) {
                  this.loadList(this.selectedTaskCategoryId);
                }
              });
          });
      });
  }

  confirmDelete(row: CategoryPositionItem): void {
    this.modal.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: this.i18n.translate('确认删除队列 {taskCategoryId} 下岗位 {positionId} 的权重映射吗？', {
        taskCategoryId: row.taskCategoryId,
        positionId: row.positionId
      }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.service
          .delete(row.taskCategoryId, row.positionId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => {
            if (this.selectedTaskCategoryId) {
              this.loadList(this.selectedTaskCategoryId);
            }
          });
      }
    });
  }

  private loadCategories(): void {
    this.service
      .queryCategories()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(list => {
        this.taskCategories = list || [];
        this.refreshTreeNodes();
        const first = this.taskCategories[0]?.taskCategoryId;
        if (first) {
          this.selectedTaskCategoryId = first;
          this.selectTreeNode(first);
          this.loadList(first);
        }
        this.cdr.detectChanges();
      });
  }

  private refreshTreeNodes(): void {
    const keyword = this.categorySearchValue.trim().toLowerCase();
    const visible = (this.taskCategories || []).filter(item => {
      if (!keyword) {
        return true;
      }
      const id = item.taskCategoryId?.toLowerCase() || '';
      const nameCn = item.taskCategoryNameCn?.toLowerCase() || '';
      const nameEn = item.taskCategoryNameEn?.toLowerCase() || '';
      return id.includes(keyword) || nameCn.includes(keyword) || nameEn.includes(keyword);
    });

    const nodes: CategoryFlatNode[] = visible.map(item => ({
      id: item.taskCategoryId,
      name: item.taskCategoryNameCn || item.taskCategoryNameEn || item.taskCategoryId,
      level: 0,
      expandable: false
    }));

    this.treeControl.dataNodes = nodes;
    this.treeDataSource = new ArrayDataSource<CategoryFlatNode>(nodes);

    if (this.selectedTaskCategoryId) {
      this.selectTreeNode(this.selectedTaskCategoryId);
    }
  }

  private selectTreeNode(taskCategoryId: string): void {
    const node = (this.treeControl.dataNodes || []).find(n => n.id === taskCategoryId);
    if (node) {
      this.treeSelection.select(node);
    } else {
      this.treeSelection.clear();
    }
  }

  private loadList(taskCategoryId: string): void {
    this.tableConfig = { ...this.tableConfig, loading: true };
    this.service
      .queryByCategory(taskCategoryId)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(list => {
        this.tableData = (list || []).map(item => ({ ...item, id: `${item.taskCategoryId}-${item.positionId}` }));
        this.tableConfig = { ...this.tableConfig, total: this.tableData.length, pageIndex: 1 };
        this.cdr.detectChanges();
      });
  }

  private validPower(power: number | null): boolean {
    if (power === null || power === undefined) {
      return false;
    }
    if (!Number.isInteger(power)) {
      return false;
    }
    return power >= 0 && power <= 999;
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '队列ID', field: 'taskCategoryId' },
        { title: '岗位ID', field: 'positionId' },
        { title: '岗位名称', field: 'positionName' },
        { title: '权重', field: 'power' },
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
}
