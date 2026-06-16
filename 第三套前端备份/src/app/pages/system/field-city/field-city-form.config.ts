import { FormFieldType, FormModalConfig, FormSelectOption } from '@shared/components/form-modal/form-modal.types';

export function getFieldCityAddFormConfig(positionOptions: FormSelectOption[]): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增工作区域映射',
    width: 620,
    fields: [
      { field: 'cityName', label: '城市', type: FormFieldType.INPUT, disabled: true },
      { field: 'positionId', label: '岗位ID', type: FormFieldType.SELECT, required: true, selectOptions: positionOptions },
      {
        field: 'power',
        label: '权重',
        type: FormFieldType.NUMBER,
        required: true,
        numberConfig: { min: 0, max: 999, step: 1, precision: 0 }
      }
    ]
  };
}

export function getFieldCityEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑工作区域映射',
    width: 620,
    fields: [
      { field: 'cityName', label: '城市', type: FormFieldType.INPUT, disabled: true },
      { field: 'positionId', label: '岗位ID', type: FormFieldType.INPUT, disabled: true },
      {
        field: 'power',
        label: '权重',
        type: FormFieldType.NUMBER,
        required: true,
        numberConfig: { min: 0, max: 999, step: 1, precision: 0 }
      }
    ]
  };
}
