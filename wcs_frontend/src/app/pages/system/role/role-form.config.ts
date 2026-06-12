import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

export function getRoleAddFormConfig(): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增角色',
    width: 720,
    fields: [
      { field: 'roleId', label: '角色ID', type: FormFieldType.INPUT, required: true },
      { field: 'roleName', label: '角色名称', type: FormFieldType.INPUT },
      { field: 'roleNameEn', label: '角色英文名称', type: FormFieldType.INPUT },
      { field: 'roleDesc', label: '角色描述', type: FormFieldType.TEXTAREA, textareaRows: { minRows: 2, maxRows: 6 } },
      { field: 'roleDescEn', label: '角色英文描述', type: FormFieldType.TEXTAREA, textareaRows: { minRows: 2, maxRows: 6 } }
    ]
  };
}

export function getRoleEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑角色',
    width: 720,
    fields: [
      { field: 'roleId', label: '角色ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'roleName', label: '角色名称', type: FormFieldType.INPUT },
      { field: 'roleNameEn', label: '角色英文名称', type: FormFieldType.INPUT },
      { field: 'roleDesc', label: '角色描述', type: FormFieldType.TEXTAREA, textareaRows: { minRows: 2, maxRows: 6 } },
      { field: 'roleDescEn', label: '角色英文描述', type: FormFieldType.TEXTAREA, textareaRows: { minRows: 2, maxRows: 6 } }
    ],
    // 编辑提交时只需要可编辑字段
    beforeSubmit: formValue => {
      const { roleId: _ignore, ...rest } = formValue as any;
      return rest;
    }
  };
}

export function getRoleViewFormConfig(): FormModalConfig {
  return {
    title: '查看角色',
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
      { field: 'roleId', label: '角色ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'roleName', label: '角色名称', type: FormFieldType.INPUT, disabled: true },
      { field: 'roleNameEn', label: '角色英文名称', type: FormFieldType.INPUT, disabled: true },
      { field: 'roleDesc', label: '角色描述', type: FormFieldType.TEXTAREA, disabled: true, textareaRows: { minRows: 2, maxRows: 6 } },
      { field: 'roleDescEn', label: '角色英文描述', type: FormFieldType.TEXTAREA, disabled: true, textareaRows: { minRows: 2, maxRows: 6 } }
    ]
  };
}
