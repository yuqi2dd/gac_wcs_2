import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

export function getCategoryPositionEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑岗位权重',
    width: 560,
    fields: [
      { field: 'taskCategoryId', label: '队列ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'positionId', label: '岗位ID', type: FormFieldType.INPUT, disabled: true },
      {
        field: 'power',
        label: '权重',
        type: FormFieldType.NUMBER,
        required: true,
        numberConfig: {
          min: 0,
          max: 999,
          step: 1,
          precision: 0
        }
      }
    ]
  };
}
