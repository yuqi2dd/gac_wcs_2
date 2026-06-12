import { SelectionModel } from '@angular/cdk/collections';
import { FlatTreeControl } from '@angular/cdk/tree';
import { ChangeDetectorRef, DestroyRef, inject, Injectable } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { BehaviorSubject } from 'rxjs';

import { PositionService, PositionTreeNode } from '@app/pages/system/position/position.service';

import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzTreeFlatDataSource, NzTreeFlattener } from 'ng-zorro-antd/tree-view';

export interface TreeNode {
  id: string;
  parentId: string | null;
  name: string;
  disabled?: boolean;
  children?: TreeNode[];
}

export interface FlatNode {
  expandable: boolean;
  name: string;
  id: string;
  level: number;
  disabled: boolean;
}

@Injectable()
export class PositionTreeService {
  TREE_DATA$ = new BehaviorSubject<NzSafeAny[]>([]);
  flatData$ = new BehaviorSubject<PositionTreeNode[]>([]);
  currentSelNode: FlatNode | null = null;
  destroyRef = inject(DestroyRef);

  private transformer = (node: TreeNode, level: number): FlatNode => ({
    expandable: !!node.children && node.children.length > 0,
    name: node.name,
    level,
    id: node.id,
    disabled: !!node.disabled
  });

  selectListSelection = new SelectionModel<FlatNode>(false);

  treeControl = new FlatTreeControl<FlatNode>(
    node => node.level,
    node => node.expandable
  );

  treeFlattener = new NzTreeFlattener(
    this.transformer,
    node => node.level,
    node => node.expandable,
    node => node.children
  );

  dataSource = new NzTreeFlatDataSource(this.treeControl, this.treeFlattener);
  hasChild = (_: number, node: FlatNode): boolean => node.expandable;

  private positionService = inject(PositionService);
  private cdr = inject(ChangeDetectorRef);

  resetTree(): void {
    if (this.currentSelNode) {
      this.selectListSelection.deselect(this.currentSelNode);
      this.currentSelNode = null;
      this.cdr.markForCheck();
    }
  }

  clickNode(node: FlatNode): void {
    this.currentSelNode = node;
    this.selectListSelection.select(node);
  }

  initData(): void {
    this.positionService
      .getTree()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(list => {
        this.flatData$.next(list || []);
        this.TREE_DATA$.next(this.buildTree(list));
      });
  }

  private buildTree(flat: PositionTreeNode[]): TreeNode[] {
    const nodeMap = new Map<string, TreeNode>();
    flat.forEach(n => {
      nodeMap.set(n.id, { id: n.id, parentId: n.parentId, name: n.name, children: [] });
    });

    const roots: TreeNode[] = [];
    nodeMap.forEach(node => {
      const parentId = node.parentId;
      const parent = parentId ? nodeMap.get(parentId) : undefined;
      if (!parent || parentId === node.id) {
        roots.push(node);
      } else {
        parent.children ||= [];
        parent.children.push(node);
      }
    });
    return roots;
  }
}
