import { Validators } from '@angular/forms';

import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

const disableBeforeToday = (current: Date): boolean => {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return current < today;
};

export function getNoticeAddFormConfig(roleOptions: Array<{ label: string; value: string }>): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增公告',
    width: 760,
    fields: [
      {
        field: 'title',
        label: '公告标题',
        type: FormFieldType.INPUT,
        required: true,
        validators: [Validators.required, Validators.maxLength(50)]
      },
      {
        field: 'body',
        label: '公告内容',
        type: FormFieldType.TEXTAREA,
        required: true,
        validators: [Validators.required, Validators.maxLength(300)],
        textareaRows: { minRows: 4, maxRows: 8 }
      },
      {
        field: 'invalidDate',
        label: '失效日期',
        type: FormFieldType.DATE,
        required: true,
        validators: [Validators.required],
        dateConfig: { format: 'yyyy-MM-dd', showToday: true, disabledDate: disableBeforeToday }
      },
      {
        field: 'roleIds',
        label: '接收角色',
        type: FormFieldType.CHECKBOX,
        required: true,
        validators: [Validators.required],
        checkboxOptions: roleOptions,
        checkboxSelectAll: true,
        checkboxSelectAllLabel: '全选'
      }
    ]
  };
}

export function getNoticeEditFormConfig(roleOptions: Array<{ label: string; value: string }>): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    ...getNoticeAddFormConfig(roleOptions),
    title: '编辑公告'
  };
}

export function getNoticeViewFormConfig(): FormModalConfig {
  return {
    title: '公告详情',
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
      { field: 'title', label: '公告标题', type: FormFieldType.INPUT, disabled: true },
      { field: 'body', label: '公告内容', type: FormFieldType.TEXTAREA, disabled: true, textareaRows: { minRows: 4, maxRows: 8 } },
      { field: 'roleNames', label: '接收角色', type: FormFieldType.INPUT, disabled: true },
      { field: 'invalidDate', label: '失效日期', type: FormFieldType.INPUT, disabled: true },
      { field: 'createUser', label: '创建人', type: FormFieldType.INPUT, disabled: true },
      { field: 'createDatetime', label: '创建时间', type: FormFieldType.INPUT, disabled: true },
      { field: 'modifyUser', label: '修改人', type: FormFieldType.INPUT, disabled: true },
      { field: 'modifyDatetime', label: '修改时间', type: FormFieldType.INPUT, disabled: true }
    ]
  };
}
