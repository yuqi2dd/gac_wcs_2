import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

export function getModelAddFormConfig(): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增模块',
    width: 720,
    fields: [
      { field: 'modelId', label: '模块ID', type: FormFieldType.INPUT, required: true },
      { field: 'modelTypeId', label: '模块类型ID', type: FormFieldType.INPUT, required: true },
      { field: 'modelName', label: '模块名称', type: FormFieldType.INPUT, required: true },
      { field: 'modelNameEng', label: '模块名称(英)', type: FormFieldType.INPUT, required: true },
      { field: 'modelUrl', label: '模块URL', type: FormFieldType.INPUT, required: true },
      { field: 'modelKey', label: '模块KEY', type: FormFieldType.INPUT, required: true },
      { field: 'icon', label: '图标', type: FormFieldType.INPUT },
      { field: 'sort', label: '显示顺序', type: FormFieldType.NUMBER, numberConfig: { min: 0, precision: 0 } }
    ]
  };
}

export function getModelEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑模块',
    width: 720,
    fields: [
      { field: 'modelId', label: '模块ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'modelTypeId', label: '模块类型ID', type: FormFieldType.INPUT },
      { field: 'modelName', label: '模块名称', type: FormFieldType.INPUT },
      { field: 'modelNameEng', label: '模块名称(英)', type: FormFieldType.INPUT },
      { field: 'modelUrl', label: '模块URL', type: FormFieldType.INPUT },
      { field: 'modelKey', label: '模块KEY', type: FormFieldType.INPUT, disabled: true },
      { field: 'icon', label: '图标', type: FormFieldType.INPUT },
      { field: 'sort', label: '显示顺序', type: FormFieldType.NUMBER, numberConfig: { min: 0, precision: 0 } }
    ],
    beforeSubmit: formValue => {
      const { modelId: _ignore, modelKey: _ignoreKey, ...rest } = formValue as Record<string, unknown>;
      return rest;
    }
  };
}

export function getModelViewFormConfig(): FormModalConfig {
  return {
    title: '查看模块',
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
      { field: 'modelId', label: '模块ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'modelTypeId', label: '模块类型ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'modelTypeNameI18N', label: '模块类型名称(多语言)', type: FormFieldType.INPUT, disabled: true },
      { field: 'modelName', label: '模块名称', type: FormFieldType.INPUT, disabled: true },
      { field: 'modelNameEng', label: '模块名称(英)', type: FormFieldType.INPUT, disabled: true },
      { field: 'modelUrl', label: '模块URL', type: FormFieldType.INPUT, disabled: true },
      { field: 'modelKey', label: '模块KEY', type: FormFieldType.INPUT, disabled: true },
      { field: 'icon', label: '图标', type: FormFieldType.INPUT, disabled: true },
      { field: 'sort', label: '显示顺序', type: FormFieldType.NUMBER, disabled: true, numberConfig: { min: 0, precision: 0 } }
    ]
  };
}
