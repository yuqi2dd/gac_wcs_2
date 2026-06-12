import { FormFieldConfig, FormFieldType, FormModalConfig, FormSelectOption } from '@shared/components/form-modal/form-modal.types';

export function getOperationLinkAddFormConfig(
  typeList: FormSelectOption[],
  isSmeList: FormSelectOption[],
  operateList: FormSelectOption[],
  caseTypeList: FormSelectOption[],
  taskCategoryList: FormSelectOption[],
  positionList: FormSelectOption[]
): Omit<FormModalConfig, 'isEditMode'> {
  const caseTypeIdField: FormFieldConfig = {
    field: 'caseTypeId',
    label: '阶段',
    type: FormFieldType.SELECT,
    selectOptions: caseTypeList,
    disabled: false
  };

  const taskCategoryIdField: FormFieldConfig = {
    field: 'taskCategoryId',
    label: '任务队列',
    type: FormFieldType.SELECT,
    selectOptions: taskCategoryList,
    disabled: false
  };

  return {
    title: '新增功能按钮配置',
    width: 720,
    fields: [
      {
        field: 'type',
        label: '类型',
        type: FormFieldType.SELECT,
        initialValue: 'T',
        required: true,
        selectOptions: typeList,
        onChange: (value, form) => {
          if (!form) {
            return;
          }
          const shouldDisable = value === 'C';
          const caseControl = form.get('caseTypeId');
          const taskControl = form.get('taskCategoryId');
          caseTypeIdField.disabled = shouldDisable;
          taskCategoryIdField.disabled = shouldDisable;

          if (shouldDisable) {
            caseControl?.disable();
            taskControl?.disable();
            caseControl?.setValue(null);
            taskControl?.setValue(null);
          } else {
            caseControl?.enable();
            taskControl?.enable();
          }
        }
      },
      {
        field: 'isSme',
        label: '零售/SME',
        type: FormFieldType.SELECT,
        initialValue: '0',
        required: true,
        selectOptions: isSmeList
      },
      {
        field: 'operateCode',
        label: '功能按钮',
        type: FormFieldType.SELECT,
        selectOptions: operateList,
        required: true
      },
      caseTypeIdField,
      taskCategoryIdField,
      {
        field: 'position',
        label: '岗位',
        type: FormFieldType.SELECT,
        selectOptions: positionList
      },
      {
        field: 'buttonOrder',
        label: '排序',
        type: FormFieldType.NUMBER,
        numberConfig: { precision: 0 }
      }
    ],
    beforeSubmit: formValue => {
      if (formValue['type'] === 'C') {
        return {
          ...formValue,
          caseTypeId: null,
          taskCategoryId: null
        };
      }
      return formValue;
    }
  };
}
