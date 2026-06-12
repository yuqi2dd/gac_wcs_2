import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';
export function getOutboundPhoneAddFormConfig(): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增外呼号码配置',
    width: 720,
    fields: [
      { field: 'phoneNo', label: '外呼号码', type: FormFieldType.INPUT},
      { field: 'isValid', label: '是否有效', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ]},
    ]
  };
}

export function getOutboundPhoneEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑外呼号码配置',
    width: 720,
    fields: [
      { field: 'phoneNo', label: '外呼号码', type: FormFieldType.INPUT, required: true},
      { field: 'isValid', label: '是否有效', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
        ]},
    ],
    // 编辑提交时只需要可编辑字段
    beforeSubmit: formValue => {
      const { roleId: _ignore, ...rest } = formValue as any;
      return rest;
    }
  };
}

export function getOutboundPhoneViewFormConfig(): FormModalConfig {
  return {
    title: '查看外呼号码配置',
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
      { field: 'phoneNo', label: '外呼号码', type: FormFieldType.INPUT, disabled: true},
      { field: 'isValid', label: '是否有效', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
        ], disabled: true},
    ]
  };
}
