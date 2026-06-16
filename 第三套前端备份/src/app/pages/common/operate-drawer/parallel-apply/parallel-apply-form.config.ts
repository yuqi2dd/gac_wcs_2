import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

export function getParallelApplyFormConfig(): FormModalConfig {
  return {
    title: '并行催收申请',
    fields: [
      {
        field: 'caseTypes',
        label: '案件类型',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'taskAssignee',
        label: '当前处理人',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'parallel',
        label: '并行阶段',
        type: FormFieldType.RADIO,
        required: true,
        errorTip: '并行阶段必填',
        radioOptions: [
          { label: '实地阶段', value: '实地阶段' },
          { label: '电催阶段', value: '电催阶段' },
          { label: '诉讼阶段', value: '诉讼阶段' }
        ]
      },
      {
        field: 'selCategory',
        label: '任务队列',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择',
        errorTip: '任务队列必填',
        selectOptions: []
      },
      {
        field: 'selPosition',
        label: '岗位',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择',
        errorTip: '岗位必填',
        selectOptions: []
      },
      {
        field: 'selUser',
        label: '用户',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择',
        errorTip: '用户必填',
        selectOptions: []
      },

      {
        field: 'comment',
        label: '备注',
        type: FormFieldType.TEXTAREA,
        required: false,
        placeholder: '请输入',
        textareaRows: { minRows: 3, maxRows: 6 }
      }
    ],
    submitText: '确认',
    cancelText: '取消'
  };
}
