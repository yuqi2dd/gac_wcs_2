import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';
export function getEmailSettingAddFormConfig(): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增邮箱管理',
    width: 720,
    fields: [
      { field: 'mailboxId', label: '邮箱ID', type: FormFieldType.INPUT},
      { field: 'mailboxName', label: '邮箱用户名称', type: FormFieldType.INPUT},
      { field: 'mailboxAddress', label: '邮箱地址', type: FormFieldType.INPUT},
      { field: 'description', label: '描述', type: FormFieldType.INPUT},
    ]
  };
}

export function getEmailSettingEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑邮箱管理',
    width: 720,
      fields: [
      { field: 'mailboxId', label: '邮箱ID', type: FormFieldType.INPUT, required: true, disabled: true},
      { field: 'mailboxName', label: '邮箱用户名称', type: FormFieldType.INPUT, required: true},
      { field: 'mailboxAddress', label: '邮箱地址', type: FormFieldType.INPUT},
      { field: 'description', label: '描述', type: FormFieldType.INPUT},
    ],
    // 编辑提交时只需要可编辑字段
    beforeSubmit: formValue => {
      const { roleId: _ignore, ...rest } = formValue as any;
      return rest;
    }
  };
}

export function getEmailSettingViewFormConfig(): FormModalConfig {
  return {
    title: '查看邮箱管理',
    width: 720,
    hideDefaultButtons: true,
    customButtons: [
      {
        text: '关闭',
        type: 'default',
        onClick: () => false
      }
    ],

     fields: [
      { field: 'mailboxId', label: '邮箱ID', type: FormFieldType.INPUT, disabled: true},
      { field: 'mailboxName', label: '邮箱用户名称', type: FormFieldType.INPUT, disabled: true},
      { field: 'mailboxAddress', label: '邮箱地址', type: FormFieldType.INPUT, disabled: true},
      { field: 'description', label: '描述', type: FormFieldType.INPUT, disabled: true},
      { field: 'updateUserId', label: '更新人', type: FormFieldType.INPUT, disabled: true},
      { field: 'updateDt', label: '更新时间', type: FormFieldType.INPUT, disabled: true},
    ],
  };
}
