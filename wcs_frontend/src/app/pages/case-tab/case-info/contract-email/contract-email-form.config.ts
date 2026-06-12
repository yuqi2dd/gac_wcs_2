import { Validators } from '@angular/forms';

import { FormModalConfig, FormFieldType } from '@shared/components/form-modal/form-modal.types';

/**
 * 邮箱表单配置 - 添加模式
 */
export function getEmailAddFormConfig(): FormModalConfig {
  return {
    title: '新增邮箱',
    fields: [
      {
        field: 'role',
        label: '角色',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择角色',
        errorTip: '请选择角色',
        selectOptions: [
          { label: '借款人', value: 'Borrower' },
          { label: '共同借款人', value: 'Co.Borrower' },
          { label: '担保人', value: 'Guarantor' },
          { label: '亲属', value: 'Relative' }
        ]
      },
      {
        field: 'name',
        label: '姓名',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: '请输入姓名',
        errorTip: '请输入姓名'
      },
      {
        field: 'email',
        label: '邮箱地址',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: '请输入邮箱地址',
        validators: [Validators.email],
        validationMessages: {
          email: '请输入有效的邮箱地址'
        }
      },
      {
        field: 'infoSource',
        label: '信息来源',
        type: FormFieldType.INPUT,
        required: false,
        initialValue: 'WCS',
        placeholder: '信息来源'
      },
      {
        field: 'validFlag',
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
    cancelText: '取消'
  };
}

/**
 * 邮箱表单配置 - 编辑模式
 */
export function getEmailEditFormConfig(): FormModalConfig {
  return {
    ...getEmailAddFormConfig(),
    title: '编辑邮箱'
  };
}
