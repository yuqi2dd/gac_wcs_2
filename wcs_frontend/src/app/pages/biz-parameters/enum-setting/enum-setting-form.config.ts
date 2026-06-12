import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';
export function getEnumSettingAddFormConfig(): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增枚举值管理',
    width: 720,
      fields: [
      { field: 'enumId', label: '枚举值ID', type: FormFieldType.NUMBER, required: true},
      { field: 'enumName', label: '枚举值类型', type: FormFieldType.INPUT, required: true},
      { field: 'id', label: 'ID', type: FormFieldType.INPUT, required: true},
      { field: 'value', label: '值', type: FormFieldType.INPUT},
      { field: 'desc', label: '描述', type: FormFieldType.INPUT},
      { field: 'descEn', label: '英文描述', type: FormFieldType.INPUT},
      { field: 'isValid', label: '是否有效', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
        ]
      },
      { field: 'order', label: '排序', type: FormFieldType.NUMBER},
    ],
  };
}

export function getEnumSettinggEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑枚举值管理',
    width: 720,
      fields: [
      { field: 'enumId', label: '枚举值ID', type: FormFieldType.NUMBER, disabled: true},
      { field: 'enumName', label: '枚举值类型', type: FormFieldType.INPUT},
      { field: 'id', label: 'ID', type: FormFieldType.INPUT},
      { field: 'value', label: '值', type: FormFieldType.INPUT},
      { field: 'desc', label: '描述', type: FormFieldType.INPUT},
      { field: 'descEn', label: '英文描述', type: FormFieldType.INPUT},
      { field: 'isValid', label: '是否有效', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
        ]
      },
      { field: 'order', label: '排序', type: FormFieldType.NUMBER},
    ],
    // 编辑提交时只需要可编辑字段
    beforeSubmit: formValue => {
      const { roleId: _ignore, ...rest } = formValue as any;
      return rest;
    }
  };
}

export function getEnumSettingViewFormConfig(): FormModalConfig {
  return {
    title: '查看枚举值管理',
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
      { field: 'enumName', label: '枚举值类型', type: FormFieldType.NUMBER, disabled: true},
      { field: 'id', label: 'ID', type: FormFieldType.INPUT, disabled: true},
      { field: 'value', label: '值', type: FormFieldType.INPUT, disabled: true},
      { field: 'desc', label: '描述', type: FormFieldType.INPUT, disabled: true},
      { field: 'descEn', label: '英文描述', type: FormFieldType.INPUT, disabled: true},
      { field: 'updateUserId', label: '更新人', type: FormFieldType.INPUT, disabled: true},
      { field: 'updateDate', label: '更新时间', type: FormFieldType.INPUT, disabled: true},
      { field: 'isValid', label: '是否有效', type: FormFieldType.INPUT, disabled: true},
      { field: 'order', label: '排序', type: FormFieldType.NUMBER, disabled: true},
    ],
  };
}
