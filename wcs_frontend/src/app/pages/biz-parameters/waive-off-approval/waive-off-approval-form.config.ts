import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

export function getWaiveOffApprovalAddFormConfig(caseStage: any, feeWaiveUserType: any, positionType: any): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增费用减免配置',
    width: 720,
    fields: [
      { field: 'caseTypeId', label: '催收阶段', type: FormFieldType.SELECT,
        selectOptions: caseStage, required: true
      },
      { field: 'userType', label: '用户类型', type: FormFieldType.SELECT,
        selectOptions: feeWaiveUserType, required: true
      },
      { field: 'positionId', label: '岗位', type: FormFieldType.SELECT,
        selectOptions: positionType, required: true
      },
      { field: 'maxWaiveAmt', label: '减免上限', type: FormFieldType.NUMBER},
      { field: 'isvalid', label: '是否有效', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ]},
    ]
  };
}

export function getWaiveOffApprovalEditFormConfig(caseStage: any, feeWaiveUserType: any, positionType: any): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑费用减免配置',
    width: 720,
    fields: [
      { field: 'caseTypeId', label: '催收阶段', type: FormFieldType.SELECT,
        selectOptions: caseStage
      },
      { field: 'userType', label: '用户类型', type: FormFieldType.SELECT,
        selectOptions: feeWaiveUserType
      },
      { field: 'positionId', label: '岗位', type: FormFieldType.SELECT,
        selectOptions: positionType
      },
      { field: 'maxWaiveAmt', label: '减免上限', type: FormFieldType.NUMBER},
      { field: 'isvalid', label: '是否有效', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ]},
    ],
    // 编辑提交时只需要可编辑字段
    beforeSubmit: formValue => {
      const { roleId: _ignore, ...rest } = formValue as any;
      return rest;
    }
  };
}

export function getWaiveOffApprovalViewFormConfig(): FormModalConfig {
  return {
    title: 'waive.off.form.viewTitle',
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
      { field: 'caseTypeId', label: '催收阶段', type: FormFieldType.INPUT, disabled: true},
      { field: 'userType', label: '用户类型', type: FormFieldType.INPUT, disabled: true},
      { field: 'positionId', label: '岗位', type: FormFieldType.INPUT, disabled: true},
      { field: 'maxWaiveAmt', label: '减免上限', type: FormFieldType.NUMBER, disabled: true},
      { field: 'isvalid', label: '是否有效', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
        ], disabled: true},
    ]
  };
}
