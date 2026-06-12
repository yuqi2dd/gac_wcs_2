import { Validators } from '@angular/forms';

import { FormModalConfig, FormFieldType } from '@shared/components/form-modal/form-modal.types';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

/**
 * 电话表单配置 - 添加模式
 */
export function getPhoneAddFormConfig(): FormModalConfig {
  return {
    title: '新增联系电话',
    fields: [
      {
        field: 'relationShip',
        label: '角色',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择关系',
        errorTip: '请选择关系',
        selectOptions: [
          { label: '借款人', value: 'Borrower' },
          { label: '共同借款人', value: 'Co.Borrower' },
          { label: '担保人', value: 'Guarantor' },
          { label: '亲属', value: 'Relative' },
          { label: '朋友', value: 'Friend' },
          { label: '同事', value: 'Colleague' }
        ]
      },
      {
        field: 'dataType',
        label: '电话类型',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择数据类型',
        errorTip: '请选择数据类型',
        selectOptions: [
          { label: '手机', value: 'Mobile Phone' },
          { label: '家庭电话', value: 'Family Phone' },
          { label: '办公电话', value: 'Office Phone' },
          { label: '其他', value: 'Other' }
        ]
      },
      {
        field: 'countryCode',
        label: '国家编号',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: '请输入国家编号',
        errorTip: '请输入国家编号'
      },
      {
        field: 'areaCode',
        label: '区号',
        type: FormFieldType.INPUT,
        required: false,
        placeholder: '请输入区号'
      },
      {
        field: 'phoneNumber',
        label: '电话号码',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: '请输入电话号码',
        validators: [Validators.pattern(/^[0-9+\-() ]+$/)],
        validationMessages: {
          pattern: '请输入有效的电话号码'
        }
      },
      {
        field: 'extension',
        label: '分机号',
        type: FormFieldType.INPUT,
        required: false,
        placeholder: '请输入分机号'
      },
      {
        field: 'isValid',
        label: '是否有效',
        type: FormFieldType.RADIO,
        required: false,
        initialValue: 'Y',
        radioOptions: [
          { label: '是', value: 'Y' },
          { label: '否', value: 'N' }
        ]
      }
    ],
    submitText: '确认',
    cancelText: '取消',
    beforeSubmit: (formValue: Record<string, NzSafeAny>) => {
      return {
        ...formValue,
        source: 'WCS',
        contactPersonName: '',
        creator: 'current_user',
        createTime: new Date().toISOString().split('T')[0],
        updateTime: '',
        recentContactTime: ''
      };
    }
  };
}

/**
 * 电话表单配置 - 编辑模式
 */
export function getPhoneEditFormConfig(): FormModalConfig {
  return {
    ...getPhoneAddFormConfig(),
    title: '编辑联系电话',
    beforeSubmit: (formValue: Record<string, NzSafeAny>) => {
      return {
        ...formValue,
        updateTime: new Date().toISOString().split('T')[0]
      };
    }
  };
}
