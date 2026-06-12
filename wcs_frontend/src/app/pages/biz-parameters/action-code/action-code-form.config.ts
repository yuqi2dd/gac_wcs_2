import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';
export function getActionCodeAddFormConfig(): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增行动代码',
    width: 720,
    fields: [
      { field: 'collectionCodeId', label: '行动代码ID', type: FormFieldType.INPUT},
      { field: 'collectionCodeName', label: '行动代码名称', type: FormFieldType.INPUT},
      { field: 'collectionCodeComment', label: '行动代码注释', type: FormFieldType.INPUT},
      { field: 'score', label: '行动代码分值', type: FormFieldType.NUMBER},
      { field: 'isContactable', label: '是否可联系', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ]},
      { field: 'isEffectable', label: '是否有效', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ]},
      { field: 'isPtpAmount', label: '是否具有承诺金额属性', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ]},
      { field: 'isStatble', label: '是否统计工作量', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ]},
      { field: 'oneContactPerDay', label: '每日一次联系', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ]},
      { field: 'timeUnit', label: '重排时间单位', type: FormFieldType.INPUT, initialValue: 'd', disabled: true},
      { field: 'appointmentDay', label: '约会天数', type: FormFieldType.NUMBER},
    ]
  };
}

export function getActionCodeEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑行动代码',
    width: 720,
    fields: [
      { field: 'collectionCodeName', label: '行动代码名称', type: FormFieldType.INPUT},
      { field: 'collectionCodeComment', label: '行动代码注释', type: FormFieldType.INPUT},
      { field: 'score', label: '行动代码分值', type: FormFieldType.NUMBER},
      { field: 'isEffectable', label: '是否有效', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ]},
      { field: 'isPtpAmount', label: '是否具有承诺金额属性', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ]},
      { field: 'oneContactPerDay', label: '每日一次联系', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ]},
      { field: 'appointmentDay', label: '约会天数', type: FormFieldType.NUMBER},
    ],
    // 编辑提交时只需要可编辑字段
    beforeSubmit: formValue => {
      const { roleId: _ignore, ...rest } = formValue as any;
      return rest;
    }
  };
}

export function getActionCodeViewFormConfig(): FormModalConfig {
  return {
    title: '查看行动代码',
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
      { field: 'collectionCodeId', label: '行动代码ID', type: FormFieldType.INPUT, disabled: true},
      { field: 'collectionCodeName', label: '行动代码名称', type: FormFieldType.INPUT, disabled: true},
      { field: 'collectionCodeComment', label: '行动代码注释', type: FormFieldType.INPUT, disabled: true},
      { field: 'score', label: '行动代码分值', type: FormFieldType.NUMBER, disabled: true},
      { field: 'isContactable', label: '是否可联系', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ], disabled: true},
      { field: 'isEffectable', label: '是否有效', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ], disabled: true},
      { field: 'isPtpAmount', label: '是否具有承诺金额属性', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ], disabled: true},
      { field: 'isStatble', label: '是否统计工作量', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ], disabled: true},
      { field: 'oneContactPerDay', label: '每日一次联系', type: FormFieldType.SELECT,
        selectOptions: [
          { label: 'Y', value: 'Y' },
          { label: 'N', value: 'N' }
      ], disabled: true},
      { field: 'timeUnit', label: '重排时间单位', type: FormFieldType.INPUT, initialValue: 'd', disabled: true},
      { field: 'appointmentDay', label: '约会天数', type: FormFieldType.NUMBER, disabled: true},
      { field: 'modifyUser', label: '更新人员', type: FormFieldType.INPUT, disabled: true},
      { field: 'modifyDatetime', label: '更新时间', type: FormFieldType.INPUT, disabled: true},
    ]
  };
}
