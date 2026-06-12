import { FormFieldConfig, FormFieldType, FormModalConfig, FormSelectOption } from '@shared/components/form-modal/form-modal.types';

export function getTabPageLinkAddFormConfig(
  typeList: FormSelectOption[],
  tabPageList: FormSelectOption[],
  caseTypeList: FormSelectOption[],
  taskCategoryList: FormSelectOption[],
  positionList: FormSelectOption[],
  isSmeList: FormSelectOption[]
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
    title: '新增案件Tab页配置',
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
          const isCaseType = value === 'C';
          const caseControl = form.get('caseTypeId');
          const taskControl = form.get('taskCategoryId');
          caseTypeIdField.disabled = isCaseType;
          taskCategoryIdField.disabled = isCaseType;

          if (isCaseType) {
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
        field: 'tabPageCode',
        label: '案件Tab页',
        type: FormFieldType.SELECT,
        selectOptions: tabPageList,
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
        field: 'pageOrder',
        label: '排序',
        type: FormFieldType.NUMBER,
        numberConfig: { min: 0, precision: 0 }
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
