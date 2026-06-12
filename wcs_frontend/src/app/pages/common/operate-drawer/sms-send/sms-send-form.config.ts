import { FormModalConfig, FormFieldType } from '@shared/components/form-modal/form-modal.types';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

/**
 * SMS 发送表单配置
 */
export function getSmsSendFormConfig(): FormModalConfig {
  return {
    title: '发送短信处理',
    fields: [
      {
        field: 'caseId',
        label: '案件ID',
        type: FormFieldType.INPUT,
        required: true,
        disabled: true
      },
      {
        field: 'customerName',
        label: '客户姓名',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'overdueAmount',
        label: '逾期金额',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'phoneNumber',
        label: '选择接手机号码',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择',
        errorTip: '请选择手机号码',
        selectOptions: [
          { label: '(客户)13******43', value: '13******43' },
          { label: '(客户)18******00', value: '18******00' }
        ]
      },
      {
        field: 'template',
        label: '适配短信模板',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择',
        errorTip: '请选择短信模板',
        selectOptions: [
          { label: 'PNB 5 Days PESO', value: 'PNB_5_DAYS_PESO' },
          { label: 'PNB 10 Days PESO', value: 'PNB_10_DAYS_PESO' },
          { label: 'PNB 15 Days PESO', value: 'PNB_15_DAYS_PESO' }
        ]
      },
      {
        field: 'content',
        label: '内容',
        type: FormFieldType.TEXTAREA,
        required: true,
        placeholder: '请输入',
        errorTip: '请输入短信内容',
        textareaRows: { minRows: 4, maxRows: 8 }
      },
      {
        field: 'sendType',
        label: '安排短信',
        type: FormFieldType.RADIO,
        required: true,
        initialValue: 'immediate',
        radioOptions: [
          { label: '实时短信', value: 'immediate' },
          { label: '定时短信', value: 'scheduled' }
        ]
      },
      {
        field: 'sendTime',
        label: '发送时间',
        type: FormFieldType.DATE,
        required: false,
        hidden: true,
        placeholder: '请选择'
      }
    ],
    submitText: '发送',
    cancelText: '取消',
    beforeSubmit: (formValue: Record<string, NzSafeAny>) => {
      return {
        ...formValue,
        sendTime: formValue['sendType'] === 'immediate' ? null : formValue['sendTime'],
        creator: 'current_user',
        createTime: new Date().toISOString()
      };
    }
  };
}
