import { Validators } from '@angular/forms';

import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

export function getReportAccessControlAddFormConfig(
  roleOptions: Array<{ label: string; value: string }>,
  categoryOptions: Array<{ label: string; value: string }>,
  typeOptions: Array<{ label: string; value: string }>,
  reportOptions: Array<{ label: string; value: string }>
): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增报表权限',
    width: 760,
    fields: [
      {
        field: 'roleId',
        label: '角色',
        type: FormFieldType.SELECT,
        required: true,
        validators: [Validators.required],
        selectOptions: roleOptions
      },
      {
        field: 'reportCategoryId',
        label: '报表大类',
        type: FormFieldType.SELECT,
        required: true,
        validators: [Validators.required],
        selectOptions: categoryOptions
      },
      {
        field: 'reportTypeId',
        label: '报表类型',
        type: FormFieldType.SELECT,
        required: true,
        validators: [Validators.required],
        selectOptions: typeOptions
      },
      {
        field: 'reportNumber',
        label: '报表代码',
        type: FormFieldType.SELECT,
        required: true,
        validators: [Validators.required],
        selectOptions: reportOptions
      }
    ]
  };
}

export function getReportAccessControlEditFormConfig(
  roleOptions: Array<{ label: string; value: string }>,
  categoryOptions: Array<{ label: string; value: string }>,
  typeOptions: Array<{ label: string; value: string }>,
  reportOptions: Array<{ label: string; value: string }>
): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    ...getReportAccessControlAddFormConfig(roleOptions, categoryOptions, typeOptions, reportOptions),
    title: '编辑报表权限'
  };
}

export function getReportAccessControlViewFormConfig(): FormModalConfig {
  return {
    title: '查看报表权限',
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
      { field: 'roleId', label: '角色', type: FormFieldType.INPUT, disabled: true },
      { field: 'reportCategoryId', label: '报表大类', type: FormFieldType.INPUT, disabled: true },
      { field: 'reportTypeId', label: '报表类型', type: FormFieldType.INPUT, disabled: true },
      { field: 'reportNumber', label: '报表代码', type: FormFieldType.INPUT, disabled: true }
    ]
  };
}
