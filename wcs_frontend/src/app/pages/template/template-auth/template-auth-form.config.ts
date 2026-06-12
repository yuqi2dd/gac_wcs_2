import { FormGroup, Validators } from '@angular/forms';
import { Observable } from 'rxjs';

import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

type SelectOption = Array<{ label: string; value: string }> | Observable<Array<{ label: string; value: string }>>;

export function getTemplateAuthAddFormConfig(
  taskCategoryOptions: Array<{ label: string; value: string }>,
  contentTypeOptions: Array<{ label: string; value: string }>,
  contentTemplateOptions: SelectOption,
  formatTemplateOptions: SelectOption,
  onContentTypeChange?: (value: NzSafeAny, form?: FormGroup) => void,
  disableContentTemplate = false,
  disableFormatTemplate = false
): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增模板权限',
    width: 760,
    fields: [
      {
        field: 'taskCategoryId',
        label: '任务队列名称',
        type: FormFieldType.SELECT,
        required: true,
        validators: [Validators.required],
        selectOptions: taskCategoryOptions
      },
      {
        field: 'contentTypeId',
        label: '模板类型',
        type: FormFieldType.SELECT,
        required: true,
        validators: [Validators.required],
        selectOptions: contentTypeOptions,
        onChange: onContentTypeChange
      },
      {
        field: 'contentTemplateId',
        label: '文本模板',
        type: FormFieldType.SELECT,
        required: false,
        selectOptions: contentTemplateOptions,
        disabled: disableContentTemplate
      },
      {
        field: 'formatId',
        label: '文档模板',
        type: FormFieldType.SELECT,
        required: false,
        selectOptions: formatTemplateOptions,
        disabled: disableFormatTemplate
      }
    ]
  };
}

export function getTemplateAuthEditFormConfig(
  taskCategoryOptions: Array<{ label: string; value: string }>,
  contentTypeOptions: Array<{ label: string; value: string }>,
  contentTemplateOptions: SelectOption,
  formatTemplateOptions: SelectOption,
  onContentTypeChange?: (value: NzSafeAny, form?: FormGroup) => void,
  disableContentTemplate = false,
  disableFormatTemplate = false
): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    ...getTemplateAuthAddFormConfig(
      taskCategoryOptions,
      contentTypeOptions,
      contentTemplateOptions,
      formatTemplateOptions,
      onContentTypeChange,
      disableContentTemplate,
      disableFormatTemplate
    ),
    title: '编辑模板权限'
  };
}

export function getTemplateAuthViewFormConfig(): FormModalConfig {
  return {
    title: '查看模板权限',
    width: 760,
    hideDefaultButtons: true,
    customButtons: [
      {
        text: '关闭',
        type: 'default',
        onClick: () => false
      }
    ],
    fields: [
      { field: 'taskCategoryId', label: '任务队列名称', type: FormFieldType.INPUT, disabled: true },
      { field: 'contentTypeId', label: '模板类型', type: FormFieldType.INPUT, disabled: true },
      { field: 'contentTemplateId', label: '文本模板', type: FormFieldType.INPUT, disabled: true },
      { field: 'formatId', label: '文档模板', type: FormFieldType.INPUT, disabled: true }
    ]
  };
}
