import { FormModalConfig, FormFieldType } from '@shared/components/form-modal/form-modal.types';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

/**
 * 外访记录表单配置
 */
export function getFieldVisitFormConfig(): FormModalConfig {
  return {
    title: '外访记录',
    fields: [
      {
        field: 'borrower',
        label: '借款人',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'caseDuePhase',
        label: '逾期阶段',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'overdueDD',
        label: '逾期天数',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'totalOdAmt',
        label: '逾期总金额',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'collector',
        label: '催收员',
        type: FormFieldType.INPUT,
        required: false,
        disabled: true
      },
      {
        field: 'addressType',
        label: '地址类型',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择',
        errorTip: '请选择地址类型',
        selectOptions: [
          { label: '家庭地址', value: 'Home address' },
          { label: '身份证地址', value: 'ID Card Address' },
          { label: '工作地址', value: 'Work Address' },
          { label: '常用地址', value: 'Frequent Address' },
          { label: '常住酒店', value: 'Permanent Hotel' },
          { label: '常用会所地址', value: 'Frequent Club Address' },
          { label: 'GPS定位地址', value: 'GPS Location Address' },
          { label: '其他地址', value: 'Other Addresses' }
        ]
      },
      {
        field: 'visitAddress',
        label: '外访地址',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: '请输入',
        errorTip: '请输入外访地址'
      },
      {
        field: 'visitorOne',
        label: '外访员1',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: '请输入',
        errorTip: '请输入外访员'
      },
      {
        field: 'visitorTwo',
        label: '外访员2',
        type: FormFieldType.INPUT,
        required: false,
        placeholder: '请输入'
      },
      {
        field: 'visitStartTime',
        label: '外访开始时间',
        type: FormFieldType.DATE,
        required: true,
        placeholder: '请选择',
        errorTip: '请选择外访开始时间',
        dateConfig: {
          showTime: true,
          format: 'yyyy-MM-dd HH:mm:ss'
        }
      },
      {
        field: 'visitEndTime',
        label: '外访结束时间',
        type: FormFieldType.DATE,
        required: true,
        placeholder: '请选择',
        errorTip: '请选择外访结束时间',
        dateConfig: {
          showTime: true,
          format: 'yyyy-MM-dd HH:mm:ss'
        }
      },
      {
        field: 'visitObj',
        label: '外访对象',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择',
        errorTip: '请选择外访对象',
        selectOptions: [
          { label: '本人', value: 'Oneself' },
          { label: '父亲', value: 'Father' },
          { label: '母亲', value: 'Mother' },
          { label: '配偶', value: 'Spouse' },
          { label: '子女', value: 'Children' },
          { label: '兄弟', value: 'Brother' },
          { label: '姐妹', value: 'Sisters' },
          { label: '其他亲属', value: 'Other Relatives' },
          { label: '朋友', value: 'Friends' },
          { label: '同学', value: 'Classmate' },
          { label: '其他', value: 'Other' }
        ]
      },
      {
        field: 'visitorResult',
        label: '外访结果',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择',
        errorTip: '请选择外访结果',
        selectOptions: [
          { label: '见到本人-还款', value: 'Meet People - Repayment' },
          { label: '见到本人-承诺还款', value: 'Meet People - Promise to Repay' },
          { label: '见到本人-无承诺', value: 'Meet People - No Commitment' },
          { label: '未见到本人', value: 'No See People' },
          { label: '失联', value: 'Lost Contact' },
          { label: '虚假地址', value: 'False Address' }
        ]
      },
      {
        field: 'visitorContent',
        label: '外访记录内容',
        type: FormFieldType.TEXTAREA,
        required: false,
        placeholder: '请输入',
        textareaRows: { minRows: 4, maxRows: 8 }
      }
    ],
    submitText: '提交',
    cancelText: '取消',
    beforeSubmit: (formValue: Record<string, NzSafeAny>) => {
      // 验证开始时间不能晚于结束时间
      if (formValue['visitStartTime'] && formValue['visitEndTime']) {
        const startTime = new Date(formValue['visitStartTime']).getTime();
        const endTime = new Date(formValue['visitEndTime']).getTime();
        if (startTime > endTime) {
          throw new Error('开始时间不能晚于结束时间');
        }
      }
      return {
        ...formValue,
        creator: 'current_user',
        createTime: new Date().toISOString()
      };
    }
  };
}
