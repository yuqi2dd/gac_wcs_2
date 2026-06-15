import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, input, output, TemplateRef } from '@angular/core';

import { AntTableConfig, AntTableComponent, SortFile } from '@shared/components/ant-table/ant-table.component';
import { CardTableWrapComponent } from '@shared/components/card-table-wrap/card-table-wrap.component';

import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

/**
 * 通用数据列表组件
 * 封装了 card-table-wrap 和 ant-table，提供统一的列表展示功能
 */
@Component({
  selector: 'app-data-list',
  templateUrl: './data-list.component.html',
  styleUrls: ['./data-list.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, CardTableWrapComponent, AntTableComponent]
})
export class DataListComponent {
  /** 表格配置 */
  readonly tableConfig = input.required<AntTableConfig>();

  /** 表格数据 */
  readonly tableData = input.required<NzSafeAny[]>();

  /** 列表标题 */
  readonly tableTitle = input<string>('数据列表');

  /** 是否使用卡片包装器，默认为 true。设置为 false 则只渲染表格。 */
  readonly useWrapper = input<boolean>(true);

  /** 是否抑制表格初始化时首次 queryParams 事件，默认抑制。 */
  readonly suppressInitialQueryParams = input<boolean>(true);

  /** 已选中的数据数组 */
  readonly checkedArray = input<NzSafeAny[]>([]);

  /** 操作按钮模板 */
  readonly btnTemplate = input<TemplateRef<NzSafeAny>>();

  /** 页码变化事件 */
  readonly pageIndexChange = output<NzTableQueryParams>();

  /** 每页条数变化事件 */
  readonly pageSizeChange = output<number>();

  /** 选中项变化事件 */
  readonly selectedChange = output<NzSafeAny[]>();

  /** 排序变化事件 */
  readonly sortChange = output<SortFile>();

  /** 重新加载事件 */
  readonly reload = output<void>();

  /** 处理页码变化 */
  handlePageIndexChange(params: NzTableQueryParams): void {
    this.pageIndexChange.emit(params);
  }

  /** 处理每页条数变化 */
  handlePageSizeChange(size: number): void {
    this.pageSizeChange.emit(size);
  }

  /** 处理选中项变化 */
  handleSelectedChange(selected: NzSafeAny[]): void {
    this.selectedChange.emit(selected);
  }

  /** 处理排序变化 */
  handleSortChange(sort: SortFile): void {
    this.sortChange.emit(sort);
  }

  /** 处理重新加载 */
  handleReload(): void {
    this.reload.emit();
  }
}
