import { FormModalConfig, FormFieldType } from '@shared/components/form-modal/form-modal.types';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

/**
 * 转阶段表单配置
 */
export function getStageTransferFormConfig(): FormModalConfig {
  return {
    title: '催收阶段转移',
    fields: [
      {
        field: 'currentStage',
        label: '当前催收阶段',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'currentUser',
        label: '当前用户',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'transferTo',
        label: '转催收阶段至',
        type: FormFieldType.RADIO,
        required: true,
        errorTip: '请选择转催收阶段',
        radioOptions: [
          { label: '电催', value: 'PHONE_COLL' },
          { label: '属地催收', value: 'TERR_COLL' },
          { label: '外包', value: 'OUT_SOURCE' },
          { label: '诉讼', value: 'LITIG_COLL' }
        ]
      },
      {
        field: 'approver',
        label: '审批人',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择',
        errorTip: '请选择审批人',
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
    cancelText: '取消',
    beforeSubmit: (formValue: Record<string, NzSafeAny>) => {
      return {
        ...formValue,
        createTime: new Date().toISOString()
      };
    }
  };
}
