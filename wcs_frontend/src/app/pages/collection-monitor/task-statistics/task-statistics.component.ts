import { Component, OnInit, ChangeDetectionStrategy, inject, ChangeDetectorRef, computed, effect } from '@angular/core';
import { finalize } from 'rxjs/operators';

import { CollectionMonitorService, TaskStatisticsNode } from '@app/pages/collection-monitor/collection-monitor.service';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { CardTableWrapComponent } from '@shared/components/card-table-wrap/card-table-wrap.component';
import { PageHeaderType } from '@shared/components/page-header/page-header.component';
import { TreeTableComponent, TreeNodeInterface } from '@shared/components/tree-table/tree-table.component';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzMessageService } from 'ng-zorro-antd/message';

// 定义符合 TreeNodeInterface 的节点类型
interface TaskStatisticsTreeNode extends TreeNodeInterface {
  id: string;
  name: string | null;
  field1: number;
  field2: number;
  field3: number;
  field4: number;
  pid?: string | null;
  children?: TaskStatisticsTreeNode[];
}

@Component({
  selector: 'app-task-statistics',
  templateUrl: './task-statistics.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzCardModule, NzGridModule, CardTableWrapComponent, TreeTableComponent]
})
export class TaskStatisticsComponent implements OnInit {
  private i18nService = inject(I18nService);
  private cdr = inject(ChangeDetectorRef);
  private dataService = inject(CollectionMonitorService);
  private messageService = inject(NzMessageService);

  // 国际化计算属性
  pageHeaderInfo = computed<Partial<PageHeaderType>>(() => ({
    title: this.i18nService.translate('催收任务统计'),
    breadcrumb: [this.i18nService.translate('催收监控'), this.i18nService.translate('催收任务统计')]
  }));

  tableTitle = computed(() => this.i18nService.translate('任务统计'));

  // 表格配置和数据
  tableConfig!: AntTableConfig;
  dataList: TaskStatisticsTreeNode[] = [];

  constructor() {
    // 监听语言变化，重新初始化表格配置
    effect(() => {
      this.i18nService.locale();
      if (this.tableConfig) {
        this.initTable();
        this.cdr.markForCheck();
      }
    });
  }

  ngOnInit(): void {
    this.initTable();
    this.loadData();
  }

  // 转换数据为树状结构
  private convertToTreeData(data: TaskStatisticsNode[]): TaskStatisticsTreeNode[] {
    const map = new Map<string, TaskStatisticsTreeNode>();
    const roots: TaskStatisticsTreeNode[] = [];

    // 为 null id 生成唯一标识的辅助函数
    const getNodeId = (item: TaskStatisticsNode, index: number): string => {
      if (item.id === null || item.id === undefined) {
        // 使用 index 确保唯一性
        return `null_node_${item.pid || 'root'}_${index}`;
      }
      return item.id;
    };

    // 创建所有节点的映射，包括 id 为 null 的节点
    data.forEach((item, index) => {
      const nodeId = getNodeId(item, index);

      const treeNode: TaskStatisticsTreeNode = {
        id: nodeId,
        name: item.name || '-', // 如果 name 也为空，显示 "-"
        field1: item.field1,
        field2: item.field2,
        field3: item.field3,
        field4: item.field4,
        pid: item.pid,
        children: []
      };
      map.set(nodeId, treeNode);
    });

    // 构建树形结构
    data.forEach((item, index) => {
      const nodeId = getNodeId(item, index);
      const node = map.get(nodeId);
      if (!node) return;

      if (!item.pid || item.pid === '0') {
        // 根节点
        roots.push(node);
      } else {
        // 子节点
        const parent = map.get(item.pid);
        if (parent) {
          if (!parent.children) {
            parent.children = [];
          }
          parent.children.push(node);
        } else {
          // 如果找不到父节点，作为根节点处理
          roots.push(node);
        }
      }
    });

    // 清理空的 children 数组
    const cleanEmptyChildren = (nodes: TaskStatisticsTreeNode[]) => {
      nodes.forEach(node => {
        if (node.children && node.children.length === 0) {
          delete node.children;
        } else if (node.children && node.children.length > 0) {
          cleanEmptyChildren(node.children);
        }
      });
    };

    cleanEmptyChildren(roots);
    return roots;
  }

  // 加载统计数据
  loadData(): void {
    this.tableConfig.loading = true;
    this.cdr.detectChanges();

    this.dataService
      .getTaskStatistics()
      .pipe(
        finalize(() => {
          this.tableConfig.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: response => {
          this.dataList = this.convertToTreeData(response);
        },
        error: error => {
          this.messageService.error('加载数据失败');
          console.error('Load task statistics error:', error);
        }
      });
  }

  changePageSize(e: number): void {
    this.tableConfig.pageSize = e;
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        {
          title: this.i18nService.translate('名称'),
          field: 'name',
          width: 200
        },
        {
          title: this.i18nService.translate('总数'),
          field: 'field1',
          width: 100
        },
        {
          title: this.i18nService.translate('已分配'),
          field: 'field2',
          width: 100
        },
        {
          title: this.i18nService.translate('处理中'),
          field: 'field3',
          width: 100
        },
        {
          title: this.i18nService.translate('待分配'),
          field: 'field4',
          width: 100
        }
      ],
      total: 0,
      showCheckbox: false,
      loading: false,
      pageSize: 10,
      pageIndex: 1,
      needNoScroll: true
    };
  }
}
