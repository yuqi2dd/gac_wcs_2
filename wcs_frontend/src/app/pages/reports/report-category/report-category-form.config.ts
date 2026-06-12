import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';
export function getReportCategoryAddFormConfig(): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增报表大类',
    width: 720,
    fields: [
      { field: 'reportCategoryId', label: '报表分类ID', type: FormFieldType.INPUT, required: true },
      { field: 'reportCategoryName', label: '报表分类名称', type: FormFieldType.INPUT, required: true }
    ]
  };
}

export function getReportCategoryEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑报表大类',
    width: 720,
    fields: [
      { field: 'reportCategoryId', label: '报表分类ID', type: FormFieldType.INPUT, required: true },
      { field: 'reportCategoryName', label: '报表分类名称', type: FormFieldType.INPUT, required: true }
    ],
    // 编辑提交时只需要可编辑字段
    beforeSubmit: formValue => {
      const { roleId: _ignore, ...rest } = formValue as any;
      return rest;
    }
  };
}

export function getReportCategoryViewFormConfig(): FormModalConfig {
  return {
    title: '查看报表大类',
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
      { field: 'reportCategoryId', label: '报表分类ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'reportCategoryName', label: '报表分类名称', type: FormFieldType.INPUT, disabled: true }
    ]
  };
}
