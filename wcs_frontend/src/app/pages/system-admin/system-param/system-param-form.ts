import { FormSelectOption, FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

export function getSystemParamAddFormConfig(orgOptions: FormSelectOption[], taskTypeOptions: FormSelectOption[], yesNoOptions: FormSelectOption[]): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增系统参数',
    width: 760,
    fields: [
      { field: 'orgId', label: '机构代码', type: FormFieldType.SELECT, required: true, selectOptions: orgOptions },
      { field: 'taskTypeId', label: '任务队列', type: FormFieldType.SELECT, required: true, selectOptions: taskTypeOptions },
      { field: 'paramName', label: '参数名称', type: FormFieldType.INPUT, required: true },
      { field: 'paramValue', label: '参数值', type: FormFieldType.INPUT, required: true },
      { field: 'paramDesc', label: '参数描述', type: FormFieldType.TEXTAREA, textareaRows: { minRows: 2, maxRows: 4 } },
      { field: 'paramDescEn', label: '参数描述(英)', type: FormFieldType.TEXTAREA, textareaRows: { minRows: 2, maxRows: 4 } },
      { field: 'isvalid', label: '有效标志', type: FormFieldType.SELECT, required: true, selectOptions: yesNoOptions }
    ]
  };
}

export function getSystemParamEditFormConfig(
  orgOptions: FormSelectOption[],
  taskTypeOptions: FormSelectOption[],
  yesNoOptions: FormSelectOption[]
): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑系统参数',
    width: 760,
    fields: [
      { field: 'orgId', label: '机构代码', type: FormFieldType.SELECT, disabled: true, selectOptions: orgOptions },
      { field: 'taskTypeId', label: '任务队列', type: FormFieldType.SELECT, disabled: true, selectOptions: taskTypeOptions },
      { field: 'paramName', label: '参数名称', type: FormFieldType.INPUT, disabled: true },
      { field: 'paramValue', label: '参数值', type: FormFieldType.INPUT },
      { field: 'paramDesc', label: '参数描述', type: FormFieldType.TEXTAREA, textareaRows: { minRows: 2, maxRows: 4 } },
      { field: 'paramDescEn', label: '参数描述(英)', type: FormFieldType.TEXTAREA, textareaRows: { minRows: 2, maxRows: 4 } },
      { field: 'isvalid', label: '有效标志', type: FormFieldType.SELECT, selectOptions: yesNoOptions }
    ],
    beforeSubmit: formValue => {
      const { orgId: _orgId, taskTypeId: _taskTypeId, paramName: _paramName, paramDescI18N: _paramDescI18N, updateDate: _updateDate, ...rest } = formValue as Record<string, unknown>;
      return rest;
    }
  };
}

export function getSystemParamViewFormConfig(orgOptions: FormSelectOption[], taskTypeOptions: FormSelectOption[], yesNoOptions: FormSelectOption[]): FormModalConfig {
  return {
    title: '查看系统参数',
    width: 760,
    hideDefaultButtons: true,
    customButtons: [
      {
        text: '关闭',
        type: 'default',
        onClick: () => false
      }
    ],
    fields: [
      { field: 'orgId', label: '机构代码', type: FormFieldType.SELECT, disabled: true, selectOptions: orgOptions },
      { field: 'taskTypeId', label: '任务队列', type: FormFieldType.SELECT, disabled: true, selectOptions: taskTypeOptions },
      { field: 'paramName', label: '参数名称', type: FormFieldType.INPUT, disabled: true },
      { field: 'paramValue', label: '参数值', type: FormFieldType.INPUT, disabled: true },
      { field: 'paramDesc', label: '参数描述', type: FormFieldType.TEXTAREA, disabled: true, textareaRows: { minRows: 2, maxRows: 4 } },
      { field: 'paramDescEn', label: '参数描述(英)', type: FormFieldType.TEXTAREA, disabled: true, textareaRows: { minRows: 2, maxRows: 4 } },
      { field: 'paramDescI18N', label: '参数描述(多语言)', type: FormFieldType.INPUT, disabled: true },
      { field: 'isvalid', label: '有效标志', type: FormFieldType.SELECT, disabled: true, selectOptions: yesNoOptions },
      { field: 'updateDate', label: '更新日期', type: FormFieldType.INPUT, disabled: true }
    ]
  };
}
