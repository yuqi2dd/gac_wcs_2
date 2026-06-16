import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, input, computed, TemplateRef } from '@angular/core';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzDescriptionsModule } from 'ng-zorro-antd/descriptions';

import { TranslatePipe } from '../../pipes/translate.pipe';

/**
 * 描述列表字段配置
 */
export interface DataTableField {
  /** 字段标题（支持国际化key） */
  title: string;
  /** 字段名 */
  field: string;
  /** 占据的列数，默认为1 */
  span?: number;
  /** 自定义格式化函数 */
  formatter?: (value: NzSafeAny) => string;
  /** 默认值，当字段值为空时显示 */
  defaultValue?: string;
  /** 自定义渲染模板 */
  template?: TemplateRef<any>;
  isTranslatable?: boolean;
}

/**
 * 数据表格配置
 */
export interface DataTableConfig {
  /** 卡片标题（支持国际化key） */
  cardTitle: string;
  /** 每行显示的列数，默认为4 */
  column?: number;
  /** 是否显示边框，默认为true */
  bordered?: boolean;
  /** 字段配置列表 */
  fields: DataTableField[];
}

/**
 * 通用数据表格组件
 * 封装 nz-card 和 nz-descriptions，用于展示详细信息
 */
@Component({
  selector: 'app-data-table',
  templateUrl: './data-table.component.html',
  styleUrls: ['./data-table.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, NzCardModule, NzDescriptionsModule, TranslatePipe]
})
export class DataTableComponent {
  /** 表格配置 */
  readonly config = input.required<DataTableConfig>();

  /** 数据源 */
  readonly data = input.required<NzSafeAny>();

  /** 是否显示卡片边框，默认为false */
  readonly cardBordered = input<boolean>(false);

  /** 额外的CSS类名 */
  readonly className = input<string>('');

  /** 计算列数 */
  readonly columnCount = computed(() => this.config().column ?? 4);

  /** 计算是否显示边框 */
  readonly isBordered = computed(() => this.config().bordered ?? true);

  /** 获取字段值 */
  getFieldValue(field: DataTableField): string {
    const value = this.data()[field.field];

    // 如果有自定义格式化函数，使用格式化函数
    if (field.formatter) {
      return field.formatter(value);
    }

    // 如果值为空，返回默认值或 '-'
    if (value === null || value === undefined || value === '') {
      return field.defaultValue ?? '-';
    }

    return value;
  }

  /** 获取字段占据的列数 */
  getFieldSpan(field: DataTableField): number {
    return field.span ?? 1;
  }
}
