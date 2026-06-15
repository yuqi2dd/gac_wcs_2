import { Validators } from '@angular/forms';

import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

const eventKeyValidators = [Validators.required, Validators.maxLength(50), Validators.pattern(/^[A-Za-z0-9_]+$/)];
const codeValidators = [Validators.required, Validators.maxLength(10), Validators.pattern(/^\d+$/)];
const descValidators = [Validators.maxLength(50)];

export function getAccountEventCodeAddFormConfig(): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增会计事件配置',
    width: 680,
    fields: [
      { field: 'eventKey', label: '主键', type: FormFieldType.INPUT, required: true, validators: eventKeyValidators },
      { field: 'mainEventType', label: '主事件编号', type: FormFieldType.INPUT, required: true, validators: codeValidators },
      { field: 'mainEventDec', label: '主事件描述', type: FormFieldType.INPUT, validators: descValidators },
      { field: 'subEventType', label: '子事件编号', type: FormFieldType.INPUT, required: true, validators: codeValidators },
      { field: 'subEventDec', label: '子事件描述', type: FormFieldType.INPUT, validators: descValidators },
      { field: 'amountCode', label: 'Amount编号', type: FormFieldType.INPUT, required: true, validators: codeValidators },
      { field: 'amountDec', label: 'Amount编号描述', type: FormFieldType.INPUT, validators: descValidators }
    ]
  };
}

export function getAccountEventCodeEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑会计事件配置',
    width: 680,
    fields: [
      { field: 'eventKey', label: '主键', type: FormFieldType.INPUT, disabled: true },
      { field: 'mainEventType', label: '主事件编号', type: FormFieldType.INPUT, required: true, validators: codeValidators },
      { field: 'mainEventDec', label: '主事件描述', type: FormFieldType.INPUT, validators: descValidators },
      { field: 'subEventType', label: '子事件编号', type: FormFieldType.INPUT, required: true, validators: codeValidators },
      { field: 'subEventDec', label: '子事件描述', type: FormFieldType.INPUT, validators: descValidators },
      { field: 'amountCode', label: 'Amount编号', type: FormFieldType.INPUT, required: true, validators: codeValidators },
      { field: 'amountDec', label: 'Amount编号描述', type: FormFieldType.INPUT, validators: descValidators }
    ]
  };
}

export function getAccountEventCodeViewFormConfig(): FormModalConfig {
  return {
    title: '查看会计事件配置',
    width: 680,
    hideDefaultButtons: true,
    customButtons: [
      {
        text: '关闭',
        type: 'default',
        onClick: () => false
      }
    ],
    fields: [
      { field: 'eventKey', label: '主键', type: FormFieldType.INPUT, disabled: true },
      { field: 'mainEventType', label: '主事件编号', type: FormFieldType.INPUT, disabled: true },
      { field: 'mainEventDec', label: '主事件描述', type: FormFieldType.INPUT, disabled: true },
      { field: 'subEventType', label: '子事件编号', type: FormFieldType.INPUT, disabled: true },
      { field: 'subEventDec', label: '子事件描述', type: FormFieldType.INPUT, disabled: true },
      { field: 'amountCode', label: 'Amount编号', type: FormFieldType.INPUT, disabled: true },
      { field: 'amountDec', label: 'Amount编号描述', type: FormFieldType.INPUT, disabled: true },
      { field: 'updateUserId', label: '更新人', type: FormFieldType.INPUT, disabled: true },
      { field: 'updateDt', label: '更新时间', type: FormFieldType.INPUT, disabled: true }
    ]
  };
}
