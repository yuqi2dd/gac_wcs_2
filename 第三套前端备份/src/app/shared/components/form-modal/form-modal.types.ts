import { TemplateRef } from '@angular/core';
import { FormGroup, ValidatorFn } from '@angular/forms';
import { Observable } from 'rxjs';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

/**
 * 表单字段类型枚举
 */
export enum FormFieldType {
  INPUT = 'input',
  PASSWORD = 'password',
  SELECT = 'select',
  TEXTAREA = 'textarea',
  NUMBER = 'number',
  DATE = 'date',
  RADIO = 'radio', // 单选
  CHECKBOX = 'checkbox', // 多选
  CUSTOM = 'custom' // 自定义模板
}

/**
 * 下拉选项接口
 */
export interface FormSelectOption {
  label: string;
  value: NzSafeAny;
  disabled?: boolean;
}

/**
 * 单选/复选框选项接口
 */
export interface FormRadioOption {
  label: string;
  value: NzSafeAny;
  disabled?: boolean;
}

/**
 * 表单字段配置接口
 */
export interface FormFieldConfig {
  /** 字段名称（对应表单控件名） */
  field: string;
  /** 字段标签 */
  label: string;
  /** 字段类型 */
  type: FormFieldType;
  /** 是否必填 */
  required?: boolean;
  /** 占位符 */
  placeholder?: string;
  /** 初始值 */
  initialValue?: NzSafeAny;
  /** 验证器 */
  validators?: ValidatorFn[];
  /** 错误提示信息 */
  errorTip?: string;
  /** 下拉选项（当 type 为 select 时使用） */
  selectOptions?: FormSelectOption[] | Observable<FormSelectOption[]>;
  /** 单选框选项（当 type 为 radio 时使用） */
  radioOptions?: FormRadioOption[];
  /** 多选框选项（当 type 为 checkbox 时使用） */
  checkboxOptions?: FormRadioOption[];
  /** 是否显示全选按钮（checkbox） */
  checkboxSelectAll?: boolean;
  /** 全选按钮文案（i18n key） */
  checkboxSelectAllLabel?: string;
  /** 是否禁用 */
  disabled?: boolean;
  /** 自定义模板（当 type 为 custom 时使用） */
  template?: TemplateRef<NzSafeAny>;
  /** 文本域行数配置 */
  textareaRows?: { minRows: number; maxRows: number };
  /** 数字输入框配置 */
  numberConfig?: {
    min?: number;
    max?: number;
    step?: number;
    precision?: number;
  };
  /** 日期选择器配置 */
  dateConfig?: {
    showTime?: boolean;
    format?: string;
    showToday?: boolean;
    disabledDate?: (current: Date) => boolean;
  };
  /** 自定义验证错误信息映射 */
  validationMessages?: Record<string, string>;
  /** 字段是否隐藏 */
  hidden?: boolean;
  /** 标签列跨度（默认 6） */
  labelSpan?: number;
  /** 控件列跨度（默认 18） */
  controlSpan?: number;
  /** 字段值变更回调 */
  onChange?: (value: NzSafeAny, form?: FormGroup) => void;
  /** 自定义模板数据 */
  templateData?: Record<string, NzSafeAny>;
  /** 自定义CSS类名 */
  customClass?: string;
}

/**
 * 自定义按钮配置接口
 */
export interface CustomButton {
  /** 按钮文本 */
  text: string;
  /** 按钮类型 */
  type?: 'default' | 'primary' | 'dashed' | 'link' | 'text';
  /** 按钮图标 */
  icon?: string;
  /** 是否禁用 */
  disabled?: boolean;
  /** 是否显示加载状态 */
  loading?: boolean;
  /** 点击回调（返回 false 阻止默认行为） */
  onClick?: (formValue?: Record<string, NzSafeAny>, formInstance?: FormGroup, config?: FormModalConfig) => boolean | void | Promise<boolean | void>;
}

/**
 * 表单模态框配置接口
 */
export interface FormModalConfig {
  /** 模态框标题 */
  title: string;
  /** 表单字段配置列表 */
  fields: FormFieldConfig[];
  /** 表单布局（水平/垂直） */
  layout?: 'horizontal' | 'vertical' | 'inline';
  /** 默认标签列跨度 */
  defaultLabelSpan?: number;
  /** 默认控件列跨度 */
  defaultControlSpan?: number;
  /** 模态框宽度，默认 600 */
  width?: number | string;
  /** 提交按钮文本 */
  submitText?: string;
  /** 取消按钮文本 */
  cancelText?: string;
  /** 是否隐藏默认按钮（submit 和 cancel） */
  hideDefaultButtons?: boolean;
  /** 自定义按钮列表 */
  customButtons?: CustomButton[];
  /** 是否是编辑模式 */
  isEditMode?: boolean;
  /** 编辑时的初始数据 */
  initialData?: Record<string, NzSafeAny>;
  /** 提交前的数据转换函数 */
  beforeSubmit?: (formValue: Record<string, NzSafeAny>) => Record<string, NzSafeAny>;
  /** 额外的只读字段（不显示在表单中，但会包含在提交数据中） */
  extraData?: Record<string, NzSafeAny>;
}

/**
 * 表单模态框数据接口（传入模态框的数据）
 */
export interface FormModalData {
  /** 表单配置 */
  config: FormModalConfig;
  /** 账户ID（可选，业务相关） */
  accountId?: string;
  /** 案件ID（可选，业务相关） */
  caseId?: string;
  /** 其他业务数据 */
  [key: string]: NzSafeAny;
}
