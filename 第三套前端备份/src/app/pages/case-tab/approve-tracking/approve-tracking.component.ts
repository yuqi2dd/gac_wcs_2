import { Component, input, signal, effect, inject, computed, ChangeDetectionStrategy } from '@angular/core';

import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { approveTrackingTableConfig } from './approve-tracking-table.config';
import { ApproveTrackingService, ApproveTrackingItem } from './approve-tracking.service';

@Component({
  selector: 'app-approve-tracking',
  templateUrl: './approve-tracking.component.html',
  styleUrls: ['./approve-tracking.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzCardModule, DataListComponent, TranslatePipe]
})
export class ApproveTrackingComponent {
  private approveTrackingService = inject(ApproveTrackingService);

  accountId = input<string>('');
  caseId = input<string>('');
  taskId = input<string>('');

  // 表格数据
  tableData = signal<ApproveTrackingItem[]>([]);

  // 表格配置
  tableConfig = signal<AntTableConfig>(approveTrackingTableConfig);

  // 计算总数
  total = computed(() => this.tableConfig().total);

  constructor() {
    // 使用 effect 监听输入参数变化，自动加载数据
    effect(() => {
      const caseId = this.caseId();

      if (caseId) {
        this.loadApproveTracking(caseId, 1, 10);
      }
    });
  }

  /**
   * 加载审批进度数据
   */
  private loadApproveTracking(caseId: string, pageNo: number, pageSize: number): void {
    this.tableConfig.update(config => ({
      ...config,
      loading: true
    }));

    this.approveTrackingService.getApproveTracking(caseId, { pageNo, pageSize }).subscribe({
      next: data => {
        if (data && data.taskList) {
          // 设置借款人名称
          const borrower = data.borrow || '';

          // 映射数据
          const mappedData = this.approveTrackingService.mapApproveTrackingData(data.taskList.items, borrower);
          this.tableData.set(mappedData);

          // 更新表格配置
          this.tableConfig.update(config => ({
            ...config,
            total: data.taskList.total,
            pageIndex: data.taskList.page,
            pageSize: data.taskList.size,
            loading: false
          }));
        }
      },
      error: (error: any) => {
        console.error('加载审批进度失败:', error);
        this.tableConfig.update(config => ({
          ...config,
          loading: false
        }));
      }
    });
  }

  /**
   * 页码变化
   */
  onPageIndexChange(params: NzTableQueryParams): void {
    const caseId = this.caseId();
    if (caseId) {
      this.loadApproveTracking(caseId, params.pageIndex, params.pageSize);
    }
  }

  /**
   * 每页条数变化
   */
  onPageSizeChange(pageSize: number): void {
    const caseId = this.caseId();
    if (caseId) {
      this.loadApproveTracking(caseId, 1, pageSize);
    }
  }
}
