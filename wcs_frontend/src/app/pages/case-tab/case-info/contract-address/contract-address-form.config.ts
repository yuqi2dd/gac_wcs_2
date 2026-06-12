import { FormModalConfig, FormFieldType } from '@shared/components/form-modal/form-modal.types';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

/**
 * 地址表单配置 - 添加模式
 */
export function getAddressAddFormConfig(): FormModalConfig {
  return {
    title: '新增联系地址',
    fields: [
      {
        field: 'relationShip',
        label: '角色',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择关系',
        errorTip: '请选择关系',
        selectOptions: []
      },
      {
        field: 'dataType',
        label: '地址类型',
        type: FormFieldType.SELECT,
        required: true,
        placeholder: '请选择地址类型',
        errorTip: '请选择地址类型',
        selectOptions: []
      },
      {
        field: 'detailedAddress',
        label: '详细地址',
        type: FormFieldType.TEXTAREA,
        required: true,
        placeholder: '请输入详细地址',
        errorTip: '请输入详细地址',
        textareaRows: { minRows: 3, maxRows: 6 }
      },
      {
        field: 'remarks',
        label: '备注',
        type: FormFieldType.TEXTAREA,
        required: false,
        placeholder: '请输入备注',
        textareaRows: { minRows: 2, maxRows: 4 }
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
        updateTime: ''
      };
    }
  };
}

/**
 * 地址表单配置 - 编辑模式
 */
export function getAddressEditFormConfig(): FormModalConfig {
  return {
    ...getAddressAddFormConfig(),
    title: '编辑联系地址',
    beforeSubmit: (formValue: Record<string, NzSafeAny>) => {
      return {
        ...formValue,
        updateTime: new Date().toISOString().split('T')[0]
      };
    }
  };
}
