import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

const yesNoOptions = [
  { label: 'Y', value: 'Y' },
  { label: 'N', value: 'N' }
];

export function getModelTypeAddFormConfig(): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: 'systemAdmin.modelType.form.addTitle',
    width: 720,
    fields: [
      { field: 'modelTypeId', label: 'systemAdmin.modelType.field.modelTypeId', type: FormFieldType.INPUT, required: true, placeholder: 'common.placeholder.input' },
      { field: 'modeltypeName', label: 'systemAdmin.modelType.field.modeltypeName', type: FormFieldType.INPUT, required: true, placeholder: 'common.placeholder.input' },
      { field: 'modeltypeNameEn', label: 'systemAdmin.modelType.field.modeltypeNameEn', type: FormFieldType.INPUT, placeholder: 'common.placeholder.input' },
      { field: 'isvalid', label: 'systemAdmin.modelType.field.isvalid', type: FormFieldType.SELECT, required: true, placeholder: 'common.placeholder.select', selectOptions: yesNoOptions },
      { field: 'icon', label: 'systemAdmin.modelType.field.icon', type: FormFieldType.INPUT, placeholder: 'common.placeholder.input' },
      { field: 'sort', label: 'systemAdmin.modelType.field.sort', type: FormFieldType.NUMBER, placeholder: 'common.placeholder.input', numberConfig: { min: 0, precision: 0 } }
    ]
  };
}

export function getModelTypeEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: 'systemAdmin.modelType.form.editTitle',
    width: 720,
    fields: [
      { field: 'modelTypeId', label: 'systemAdmin.modelType.field.modelTypeId', type: FormFieldType.INPUT, disabled: true },
      { field: 'modeltypeName', label: 'systemAdmin.modelType.field.modeltypeName', type: FormFieldType.INPUT, placeholder: 'common.placeholder.input' },
      { field: 'modeltypeNameEn', label: 'systemAdmin.modelType.field.modeltypeNameEn', type: FormFieldType.INPUT, placeholder: 'common.placeholder.input' },
      { field: 'isvalid', label: 'systemAdmin.modelType.field.isvalid', type: FormFieldType.SELECT, placeholder: 'common.placeholder.select', selectOptions: yesNoOptions },
      { field: 'icon', label: 'systemAdmin.modelType.field.icon', type: FormFieldType.INPUT, placeholder: 'common.placeholder.input' },
      { field: 'sort', label: 'systemAdmin.modelType.field.sort', type: FormFieldType.NUMBER, placeholder: 'common.placeholder.input', numberConfig: { min: 0, precision: 0 } }
    ],
    beforeSubmit: formValue => {
      const { modelTypeId: _ignore, modeltypeNameI18N: _ignoreI18n, ...rest } = formValue as any;
      return rest;
    }
  };
}

export function getModelTypeViewFormConfig(): FormModalConfig {
  return {
    title: 'systemAdmin.modelType.form.viewTitle',
    width: 720,
    hideDefaultButtons: true,
    customButtons: [
      {
        text: 'common.button.close',
        type: 'default',
        onClick: () => false
      }
    ],
    fields: [
      { field: 'modelTypeId', label: 'systemAdmin.modelType.field.modelTypeId', type: FormFieldType.INPUT, disabled: true },
      { field: 'modeltypeName', label: 'systemAdmin.modelType.field.modeltypeName', type: FormFieldType.INPUT, disabled: true },
      { field: 'modeltypeNameEn', label: 'systemAdmin.modelType.field.modeltypeNameEn', type: FormFieldType.INPUT, disabled: true },
      { field: 'modeltypeNameI18N', label: 'systemAdmin.modelType.field.modeltypeNameI18N', type: FormFieldType.INPUT, disabled: true },
      { field: 'isvalid', label: 'systemAdmin.modelType.field.isvalid', type: FormFieldType.SELECT, disabled: true, selectOptions: yesNoOptions },
      { field: 'icon', label: 'systemAdmin.modelType.field.icon', type: FormFieldType.INPUT, disabled: true },
      { field: 'sort', label: 'systemAdmin.modelType.field.sort', type: FormFieldType.NUMBER, disabled: true, numberConfig: { min: 0, precision: 0 } }
    ]
  };
}
