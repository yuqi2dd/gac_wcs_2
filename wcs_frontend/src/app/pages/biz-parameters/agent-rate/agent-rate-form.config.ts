import { Validators } from '@angular/forms';

import { FormFieldType, FormModalConfig, FormSelectOption } from '@shared/components/form-modal/form-modal.types';

import { AgentRateOption } from './agent-rate.service';

function toSelectOptions(options: AgentRateOption[]): FormSelectOption[] {
  return options.map(item => ({
    value: item.value,
    label: item.label || item.value
  }));
}

function rateField(field: string, label: string) {
  return {
    field,
    label,
    type: FormFieldType.NUMBER,
    required: true,
    validators: [Validators.required, Validators.min(0), Validators.max(999.99)],
    numberConfig: { min: 0, max: 999.99, step: 0.01, precision: 2 }
  };
}

export function buildAgentRateAddFormConfig(agentOptions: AgentRateOption[]): FormModalConfig {
  return {
    title: '新增外包公司费率',
    width: 760,
    submitText: '保存',
    fields: [
      {
        field: 'agentId',
        label: '外包公司名称',
        type: FormFieldType.SELECT,
        required: true,
        selectOptions: toSelectOptions(agentOptions)
      },
      rateField('rateFirst', '一手费率'),
      rateField('rateSecond', '二手费率'),
      rateField('rateThird', '三手费率'),
      rateField('rateFour', '四手费率'),
      rateField('rateFive', '五手费率'),
      rateField('rateSix', '六手费率'),
      rateField('rateSeven', '七手费率'),
      rateField('rateEight', '八手费率')
    ]
  };
}

export function buildAgentRateEditFormConfig(agentNameLabel = '外包公司名称'): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑外包公司费率',
    width: 760,
    submitText: '保存',
    fields: [
      { field: 'agentId', label: '外包公司ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'agentName', label: agentNameLabel, type: FormFieldType.INPUT, disabled: true },
      rateField('rateFirst', '一手费率'),
      rateField('rateSecond', '二手费率'),
      rateField('rateThird', '三手费率'),
      rateField('rateFour', '四手费率'),
      rateField('rateFive', '五手费率'),
      rateField('rateSix', '六手费率'),
      rateField('rateSeven', '七手费率'),
      rateField('rateEight', '八手费率')
    ]
  };
}

export function buildAgentRateViewFormConfig(agentNameLabel = '外包公司名称'): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    ...buildAgentRateEditFormConfig(agentNameLabel),
    title: '查看外包公司费率',
    submitText: '关闭',
    cancelText: '关闭',
    fields: buildAgentRateEditFormConfig(agentNameLabel).fields.map(field => ({ ...field, disabled: true }))
  };
}
