import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

const yesNoOptions = [
  { label: 'Y', value: 'Y' },
  { label: 'N', value: 'N' }
];

export function getModelTypeAddFormConfig(): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增模块类型',
    width: 720,
    fields: [
      { field: 'modelTypeId', label: '模块类型ID', type: FormFieldType.INPUT, required: true, placeholder: '请输入' },
      { field: 'modeltypeName', label: '模块类型名称', type: FormFieldType.INPUT, required: true, placeholder: '请输入' },
      { field: 'modeltypeNameEn', label: '模块类型名称(英)', type: FormFieldType.INPUT, placeholder: '请输入' },
      { field: 'isvalid', label: '有效标志', type: FormFieldType.SELECT, required: true, placeholder: '请选择', selectOptions: yesNoOptions },
      { field: 'icon', label: '图标', type: FormFieldType.INPUT, placeholder: '请输入' },
      { field: 'sort', label: '显示顺序', type: FormFieldType.NUMBER, placeholder: '请输入', numberConfig: { min: 0, precision: 0 } }
    ]
  };
}

export function getModelTypeEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑模块类型',
    width: 720,
    fields: [
      { field: 'modelTypeId', label: '模块类型ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'modeltypeName', label: '模块类型名称', type: FormFieldType.INPUT, placeholder: '请输入' },
      { field: 'modeltypeNameEn', label: '模块类型名称(英)', type: FormFieldType.INPUT, placeholder: '请输入' },
      { field: 'isvalid', label: '有效标志', type: FormFieldType.SELECT, placeholder: '请选择', selectOptions: yesNoOptions },
      { field: 'icon', label: '图标', type: FormFieldType.INPUT, placeholder: '请输入' },
      { field: 'sort', label: '显示顺序', type: FormFieldType.NUMBER, placeholder: '请输入', numberConfig: { min: 0, precision: 0 } }
    ],
    beforeSubmit: formValue => {
      const { modelTypeId: _ignore, modeltypeNameI18N: _ignoreI18n, ...rest } = formValue as any;
      return rest;
    }
  };
}

export function getModelTypeViewFormConfig(): FormModalConfig {
  return {
    title: '查看模块类型',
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
      { field: 'modelTypeId', label: '模块类型ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'modeltypeName', label: '模块类型名称', type: FormFieldType.INPUT, disabled: true },
      { field: 'modeltypeNameEn', label: '模块类型名称(英)', type: FormFieldType.INPUT, disabled: true },
      { field: 'modeltypeNameI18N', label: '模块类型名称(多语言)', type: FormFieldType.INPUT, disabled: true },
      { field: 'isvalid', label: '有效标志', type: FormFieldType.SELECT, disabled: true, selectOptions: yesNoOptions },
      { field: 'icon', label: '图标', type: FormFieldType.INPUT, disabled: true },
      { field: 'sort', label: '显示顺序', type: FormFieldType.NUMBER, disabled: true, numberConfig: { min: 0, precision: 0 } }
    ]
  };
}
