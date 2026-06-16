import { Component, OnInit, ChangeDetectionStrategy, inject, ChangeDetectorRef, computed, effect } from '@angular/core';
import { finalize } from 'rxjs/operators';

import { CollectionMonitorService, TaskStatTreeNode } from '@app/pages/collection-monitor/collection-monitor.service';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { CardTableWrapComponent } from '@shared/components/card-table-wrap/card-table-wrap.component';
import { PageHeaderType } from '@shared/components/page-header/page-header.component';
import { TreeTableComponent } from '@shared/components/tree-table/tree-table.component';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzGridModule } from 'ng-zorro-antd/grid';

@Component({
  selector: 'app-task-dispatching',
  templateUrl: './task-dispatching.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    //PageHeaderComponent,
    NzCardModule,
    NzGridModule,
    CardTableWrapComponent,
    TreeTableComponent
  ]
})
export class TaskDispatchingComponent implements OnInit {
  private i18nService = inject(I18nService);
  private cdr = inject(ChangeDetectorRef);
  private dataService = inject(CollectionMonitorService);

  // 国际化计算属性
  pageHeaderInfo = computed<Partial<PageHeaderType>>(() => ({
    title: this.i18nService.translate('催收任务分布'),
    breadcrumb: [this.i18nService.translate('催收监控'), this.i18nService.translate('催收任务分布')]
  }));

  positionTableTitle = computed(() => this.i18nService.translate('岗位任务数量'));
  collectorTableTitle = computed(() => this.i18nService.translate('催收员任务数量'));

  // 表格配置和数据
  positionTableConfig!: AntTableConfig;
  collectorTableConfig!: AntTableConfig;
  positionDataList: TaskStatTreeNode[] = [];
  collectorDataList: TaskStatTreeNode[] = [];

  constructor() {
    // 监听语言变化，重新初始化表格配置
    effect(() => {
      this.i18nService.locale();
      if (this.positionTableConfig && this.collectorTableConfig) {
        this.initTables();
        this.cdr.markForCheck();
      }
    });
  }

  ngOnInit(): void {
    this.initTables();
    this.loadStatList();
  }

  // 转换数据为树状结构
  private convertToTreeData(dataMap: Record<string, any>, statMap: Record<string, any>, categoryMap: Record<string, string>, type: 'position' | 'user'): TaskStatTreeNode[] {
    return Object.keys(statMap).map(id => {
      const stat = statMap[id];
      const name = dataMap[id] || id;

      // 创建子节点
      const children = Object.keys(stat.detailMap).map(categoryId => ({
        id: `${id}-${categoryId}`,
        name: categoryMap[categoryId] || categoryId,
        count: stat.detailMap[categoryId],
        type
      }));

      return {
        id,
        name,
        count: stat.count,
        type,
        children: children.length > 0 ? children : undefined
      };
    });
  }

  // 加载统计列表数据
  loadStatList(): void {
    this.positionTableConfig.loading = true;
    this.collectorTableConfig.loading = true;
    this.cdr.detectChanges();

    this.dataService
      .getTaskStatList()
      .pipe(
        finalize(() => {
          this.positionTableConfig.loading = false;
          this.collectorTableConfig.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe(response => {
        this.positionDataList = this.convertToTreeData(response.positionMap, response.positionStat, response.categoryMap, 'position');
        this.collectorDataList = this.convertToTreeData(response.userMap, response.userStat, response.categoryMap, 'user');
      });
  }

  changePositionPageSize(e: number): void {
    this.positionTableConfig.pageSize = e;
  }

  changeCollectorPageSize(e: number): void {
    this.collectorTableConfig.pageSize = e;
  }

  private initTables(): void {
    const createTableConfig = (titleKey: string): AntTableConfig => ({
      headers: [
        {
          title: this.i18nService.translate(titleKey),
          field: 'name'
        },
        {
          title: this.i18nService.translate('数量'),
          field: 'count',
          width: 100
        }
      ],
      total: 0,
      showCheckbox: false,
      loading: false,
      pageSize: 10,
      pageIndex: 1,
      needNoScroll: true
    });

    this.positionTableConfig = createTableConfig('岗位');
    this.collectorTableConfig = createTableConfig('用户');
  }
}
