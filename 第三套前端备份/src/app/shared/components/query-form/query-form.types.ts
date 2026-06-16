import { TemplateRef } from '@angular/core';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

/**
 * 查询表单字段类型枚举
 */
export enum QueryFieldType {
  INPUT = 'input',
  SELECT = 'select',
  RADIO = 'radio', // 单选按钮
  DATE = 'date',
  DATE_RANGE = 'dateRange',
  NUMBER = 'number',
  TEXTAREA = 'textarea',
  CUSTOM = 'custom' // 自定义模板
}

/**
 * 下拉选项接口
 */
export interface SelectOption {
  label: string;
  value: NzSafeAny;
}

/**
 * 查询字段配置接口
 */
export interface QueryFieldConfig {
  /** 字段名称（对应表单字段） */
  field: string;
  /** 字段标签 */
  label: string;
  /** 字段类型 */
  type: QueryFieldType;
  /** 是否必填 */
  required?: boolean;
  /** 占位符 */
  placeholder?: string;
  /** 下拉选项（当 type 为 select 时使用） */
  options?: SelectOption[] | string[];
  /** 是否可清除 */
  allowClear?: boolean;
  /** 数字输入框最小值 */
  min?: number;
  /** 数字输入框最大值 */
  max?: number;
  /** 数字输入框步长 */
  step?: number;
  /** 自定义模板（当 type 为 custom 时使用） */
  template?: TemplateRef<NzSafeAny>;
  /** 是否在展开区域显示（false 表示默认显示，true 表示在展开区域） */
  isCollapsible?: boolean;
  /** 值变化时是否自动触发查询 */
  autoSearch?: boolean;
  /** 响应式布局配置 */
  span?: {
    xs?: number;
    sm?: number;
    md?: number;
    lg?: number;
    xl?: number;
    xxl?: number;
  };
}

/**
 * 查询表单配置接口
 */
export interface QueryFormConfig {
  /** 字段配置列表 */
  fields: QueryFieldConfig[];
  /** 是否支持展开/收起 */
  collapsible?: boolean;
  /** 默认是否展开 */
  defaultCollapsed?: boolean;
  /** 表单布局间距 */
  gutter?: { xs: number; sm: number; md: number; lg?: number; xl?: number };
  /** 默认列跨度 */
  defaultSpan?: {
    xs: number;
    sm: number;
    md: number;
    lg: number;
    xl: number;
    xxl: number;
  };
}
