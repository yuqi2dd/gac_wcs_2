import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

export function getCaseTypeAddFormConfig(): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增案件类型配置',
    width: 640,
    fields: [
      { field: 'caseTypeId', label: '案件类型ID', type: FormFieldType.INPUT, required: true },
      { field: 'caseTypeNameCn', label: '案件类型名称', type: FormFieldType.INPUT, required: true },
      { field: 'caseTypeNameEn', label: '案件类型名称（英）', type: FormFieldType.INPUT }
    ]
  };
}

export function getCaseTypeEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑案件类型配置',
    width: 640,
    fields: [
      { field: 'caseTypeId', label: '案件类型ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'caseTypeNameCn', label: '案件类型名称', type: FormFieldType.INPUT, required: true },
      { field: 'caseTypeNameEn', label: '案件类型名称（英）', type: FormFieldType.INPUT }
    ]
  };
}

export function getCaseTypeViewFormConfig(): FormModalConfig {
  return {
    title: '查看案件类型配置',
    width: 640,
    hideDefaultButtons: true,
    customButtons: [
      {
        text: '关闭',
        type: 'default',
        onClick: () => false
      }
    ],
    fields: [
      { field: 'caseTypeId', label: '案件类型ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'caseTypeNameCn', label: '案件类型名称', type: FormFieldType.INPUT, disabled: true },
      { field: 'caseTypeNameEn', label: '案件类型名称（英）', type: FormFieldType.INPUT, disabled: true }
    ]
  };
}
