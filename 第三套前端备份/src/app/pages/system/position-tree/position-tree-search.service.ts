import { inject, Injectable } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { BehaviorSubject, combineLatest } from 'rxjs';
import { debounceTime, distinctUntilChanged, map } from 'rxjs/operators';

import { FilteredTreeResult, TreeNode } from './filtered-tree-result';
import { FlatNode, PositionTreeService } from './position-tree.service';

@Injectable()
export class PositionTreeSearchService {
  private positionTreeService = inject(PositionTreeService);

  expandedNodes: FlatNode[] = [];
  searchValue = '';
  originData$ = this.positionTreeService.TREE_DATA$;
  searchValue$ = new BehaviorSubject<string>('');

  filteredData$ = combineLatest([
    this.originData$,
    this.searchValue$.pipe(
      debounceTime(200),
      distinctUntilChanged(),
      map(value => (this.searchValue = value))
    )
  ]).pipe(map(([data, value]) => (value ? this.filterTreeData(data as TreeNode[], value) : new FilteredTreeResult(data as TreeNode[]))));

  constructor() {
    this.filteredData$.pipe(takeUntilDestroyed()).subscribe(result => {
      this.positionTreeService.dataSource.setData(result.treeData);

      const hasSearchValue = !!this.searchValue;
      if (hasSearchValue) {
        if (this.expandedNodes.length === 0) {
          this.expandedNodes = this.positionTreeService.treeControl.expansionModel.selected;
          this.positionTreeService.treeControl.expansionModel.clear();
        }
        // @ts-ignore
        this.positionTreeService.treeControl.expansionModel.select(...result.needsToExpanded);
      } else {
        if (this.expandedNodes.length) {
          this.positionTreeService.treeControl.expansionModel.clear();
          this.positionTreeService.treeControl.expansionModel.select(...this.expandedNodes);
          this.expandedNodes = [];
        }
      }
      this.positionTreeService.treeControl.expandAll();
    });
  }

  filterTreeData(data: TreeNode[], value: string): FilteredTreeResult {
    const needsToExpanded = new Set<TreeNode>();
    const _filter = (node: TreeNode, result: TreeNode[]): TreeNode[] => {
      if (node.name.search(value) !== -1) {
        result.push(node);
        return result;
      }
      if (Array.isArray(node.children)) {
        const nodes = node.children.reduce((a, b) => _filter(b, a), [] as TreeNode[]);
        if (nodes.length) {
          const parentNode = { ...node, children: nodes };
          // @ts-ignore
          needsToExpanded.add(parentNode);
          // @ts-ignore
          result.push(parentNode);
        }
      }
      return result;
    };
    const treeData = data.reduce((a, b) => _filter(b, a), [] as TreeNode[]);
    return new FilteredTreeResult(treeData, [...needsToExpanded]);
  }
}
