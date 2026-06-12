import { NgTemplateOutlet } from '@angular/common';
import { Component, ChangeDetectionStrategy, OnInit, input, output, signal, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzInputNumberModule } from 'ng-zorro-antd/input-number';
import { NzRadioModule } from 'ng-zorro-antd/radio';
import { NzSelectModule } from 'ng-zorro-antd/select';

import { QueryFormConfig, QueryFieldConfig, QueryFieldType, SelectOption } from './query-form.types';
import { WaterMarkComponent } from '../water-mark/water-mark.component';

@Component({
  selector: 'app-query-form',
  templateUrl: './query-form.component.html',
  styleUrls: ['./query-form.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    FormsModule,
    NgTemplateOutlet,
    NzCardModule,
    NzFormModule,
    NzGridModule,
    NzInputModule,
    NzButtonModule,
    NzIconModule,
    NzSelectModule,
    NzRadioModule,
    NzDatePickerModule,
    NzInputNumberModule,
    WaterMarkComponent,
    TranslatePipe
  ]
})
export class QueryFormComponent implements OnInit {
  /** 查询表单配置 */
  readonly config = input.required<QueryFormConfig>();

  /** 查询参数（双向绑定） */
  readonly queryParams = input.required<Record<string, NzSafeAny>>();
  readonly queryParamsChange = output<Record<string, NzSafeAny>>();

  /** 查询事件 */
  readonly search = output<Record<string, NzSafeAny>>();

  /** 重置事件 */
  readonly reset = output<void>();

  /** 是否收起 */
  readonly isCollapsed = signal(true);

  /** 字段类型枚举（模板中使用） */
  readonly QueryFieldType = QueryFieldType;

  /** 默认布局配置 */
  private readonly defaultGutter = { xs: 8, sm: 16, md: 24 };
  private readonly defaultSpan = {
    xs: 24,
    sm: 24,
    md: 12,
    lg: 8,
    xl: 8,
    xxl: 8
  };

  /** 计算后的布局配置 */
  readonly gutter = computed(() => this.config().gutter || this.defaultGutter);

  /** 计算需要显示的字段 */
  readonly visibleFields = computed(() => {
    const fields = this.config().fields;
    const collapsed = this.isCollapsed();
    const collapsible = this.config().collapsible;

    if (!collapsible || !collapsed) {
      return fields;
    }

    return fields.filter(field => !field.isCollapsible);
  });

  /** 是否存在未填写的必填项（用于禁用搜索按钮） */
  readonly hasMissingRequired = computed(() => {
    const params = this.queryParams();
    return this.config().fields.some(field => {
      if (!field.required) {
        return false;
      }
      const value = params[field.field];
      return this.isEmptyValue(value, field.type);
    });
  });

  private isEmptyValue(value: NzSafeAny, type: QueryFieldType): boolean {
    if (value === null || value === undefined) {
      return true;
    }
    if (typeof value === 'string') {
      return value.trim() === '';
    }
    if (type === QueryFieldType.DATE_RANGE && Array.isArray(value)) {
      // range picker 通常是 [start, end]
      return value.length < 2 || value[0] == null || value[1] == null;
    }
    if (Array.isArray(value)) {
      return value.length === 0;
    }
    return false;
  }

  /** 获取字段的布局配置 */
  getFieldSpan(field: QueryFieldConfig) {
    const configSpan = this.config().defaultSpan || this.defaultSpan;
    const fieldSpan = field.span;

    // 合并字段自定义的 span 和默认 span，确保所有属性都有值
    return {
      xs: fieldSpan?.xs ?? configSpan.xs,
      sm: fieldSpan?.sm ?? configSpan.sm,
      md: fieldSpan?.md ?? configSpan.md,
      lg: fieldSpan?.lg ?? configSpan.lg,
      xl: fieldSpan?.xl ?? configSpan.xl,
      xxl: fieldSpan?.xxl ?? configSpan.xxl
    };
  }

  /** 获取下拉选项 */
  getSelectOptions(field: QueryFieldConfig): SelectOption[] {
    if (!field.options) {
      return [];
    }

    // 如果是字符串数组，转换为 SelectOption 格式
    if (typeof field.options[0] === 'string') {
      return (field.options as string[]).map(opt => ({
        label: opt,
        value: opt
      }));
    }

    return field.options as SelectOption[];
  }

  /** 切换展开/收起 */
  toggleCollapse(): void {
    this.isCollapsed.update(val => !val);
  }

  /** 处理查询 */
  handleSearch(): void {
    if (this.hasMissingRequired()) {
      return;
    }
    this.search.emit(this.queryParams());
  }

  /** 处理重置 */
  handleReset(): void {
    // 清空所有查询参数
    const params = this.queryParams();
    Object.keys(params).forEach(key => {
      params[key] = undefined;
    });
    this.queryParamsChange.emit(params);
    this.reset.emit();
  }

  /** 更新查询参数 */
  updateQueryParam(field: string, value: NzSafeAny): void {
    const params = { ...this.queryParams() };
    params[field] = value;
    this.queryParamsChange.emit(params);

    // 如果字段配置了自动查询，则自动触发查询
    const fieldConfig = this.config().fields.find(f => f.field === field);
    if (fieldConfig?.autoSearch) {
      // 使用 setTimeout 确保参数更新后再触发查询
      setTimeout(() => {
        this.search.emit(params);
      }, 0);
    }
  }

  ngOnInit(): void {
    // 初始化时设置默认收起状态
    const defaultCollapsed = this.config().defaultCollapsed;
    if (defaultCollapsed !== undefined) {
      this.isCollapsed.set(defaultCollapsed);
    }
  }
}
