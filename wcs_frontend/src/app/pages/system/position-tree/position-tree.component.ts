import { SelectionModel } from '@angular/cdk/collections';
import { FlatTreeControl } from '@angular/cdk/tree';
import { Component, OnInit, ChangeDetectionStrategy, DestroyRef, inject, output } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';

import { PositionTreeNode } from '@app/pages/system/position/position.service';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzHighlightModule } from 'ng-zorro-antd/core/highlight';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzTreeViewModule } from 'ng-zorro-antd/tree-view';

import { PositionTreeSearchService } from './position-tree-search.service';
import { FlatNode, PositionTreeService } from './position-tree.service';

@Component({
  selector: 'app-position-tree',
  templateUrl: './position-tree.component.html',
  styleUrls: ['./position-tree.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  providers: [PositionTreeService, PositionTreeSearchService],
  imports: [NzCardModule, NzButtonModule, NzInputModule, FormsModule, NzIconModule, NzTreeViewModule, NzHighlightModule, TranslatePipe]
})
export class PositionTreeComponent implements OnInit {
  selectListSelection: SelectionModel<FlatNode>;
  treeControl: FlatTreeControl<FlatNode>;
  readonly positionIdChange = output<string>();
  readonly treeDataChange = output<PositionTreeNode[]>();

  private destroyRef = inject(DestroyRef);
  private autoSelected = false;

  positionTreeService = inject(PositionTreeService);
  positionTreeSearchService = inject(PositionTreeSearchService);

  constructor() {
    this.selectListSelection = this.positionTreeService.selectListSelection;
    this.treeControl = this.positionTreeService.treeControl;
  }

  changeSearch(event: string): void {
    this.positionTreeSearchService.searchValue$.next(event);
  }

  clickNode(node: FlatNode): void {
    this.positionTreeService.clickNode(node);
    this.positionIdChange.emit(node.id);
  }

  resetTree(): void {
    this.positionTreeService.resetTree();
  }

  reload(): void {
    this.positionTreeService.initData();
  }

  ngOnInit(): void {
    this.positionTreeService.flatData$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(list => {
      this.treeDataChange.emit(list);
    });

    this.positionTreeService.initData();

    // 从菜单进入页面时：默认选中“最上级岗位”的第一个节点
    // 依赖 filteredData$ 来确保 dataSource/treeControl 已完成 setData。
    this.positionTreeSearchService.filteredData$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      if (this.autoSelected) {
        return;
      }
      if (this.positionTreeSearchService.searchValue) {
        return;
      }
      if (this.positionTreeService.currentSelNode) {
        return;
      }

      const nodes = this.treeControl.dataNodes || [];
      const firstRoot = nodes.find(n => n.level === 0) ?? nodes[0];
      if (!firstRoot) {
        return;
      }

      this.positionTreeService.clickNode(firstRoot);
      this.positionIdChange.emit(firstRoot.id);
      this.autoSelected = true;
    });
  }
}
