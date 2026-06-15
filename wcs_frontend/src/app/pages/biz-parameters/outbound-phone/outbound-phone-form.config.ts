import { Validators } from '@angular/forms';

import { FormFieldType, FormModalConfig, FormSelectOption } from '@shared/components/form-modal/form-modal.types';

const phoneNoValidators = [Validators.required, Validators.pattern(/^\d{1,8}$/)];

const I18N = {
  addTitle: '\u65b0\u589e\u5916\u547c\u53f7\u7801\u914d\u7f6e',
  editTitle: '\u7f16\u8f91\u5916\u547c\u53f7\u7801\u914d\u7f6e',
  viewTitle: '\u67e5\u770b\u5916\u547c\u53f7\u7801\u914d\u7f6e',
  mappingAddTitle: '\u65b0\u589e\u5916\u547c\u53f7\u7801\u961f\u5217\u6620\u5c04',
  close: '\u5173\u95ed',
  phoneNo: '\u5916\u547c\u53f7\u7801',
  isValid: '\u662f\u5426\u6709\u6548',
  updateUserId: '\u66f4\u65b0\u7528\u6237',
  updateDt: '\u66f4\u65b0\u65e5\u671f',
  taskCategoryId: '\u4efb\u52a1\u961f\u5217',
  requiredPhoneNo: '\u8bf7\u8f93\u5165\u5916\u547c\u53f7\u7801',
  invalidPhoneNo: '\u5916\u547c\u53f7\u7801\u5fc5\u987b\u4e3a 1 \u5230 8 \u4f4d\u6570\u5b57'
} as const;

export function getOutboundPhoneAddFormConfig(validOptions: FormSelectOption[]): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: I18N.addTitle,
    width: 640,
    fields: [
      {
        field: 'phoneNo',
        label: I18N.phoneNo,
        type: FormFieldType.INPUT,
        required: true,
        validators: phoneNoValidators,
        validationMessages: {
          required: I18N.requiredPhoneNo,
          pattern: I18N.invalidPhoneNo
        }
      },
      { field: 'isValid', label: I18N.isValid, type: FormFieldType.SELECT, required: true, selectOptions: validOptions, initialValue: 'Y' }
    ]
  };
}

export function getOutboundPhoneEditFormConfig(validOptions: FormSelectOption[]): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: I18N.editTitle,
    width: 640,
    fields: [
      { field: 'sapId', label: 'SAP ID', type: FormFieldType.INPUT, hidden: true },
      {
        field: 'phoneNo',
        label: I18N.phoneNo,
        type: FormFieldType.INPUT,
        required: true,
        validators: phoneNoValidators,
        validationMessages: {
          required: I18N.requiredPhoneNo,
          pattern: I18N.invalidPhoneNo
        }
      },
      { field: 'isValid', label: I18N.isValid, type: FormFieldType.SELECT, required: true, selectOptions: validOptions }
    ]
  };
}

export function getOutboundPhoneViewFormConfig(validOptions: FormSelectOption[]): FormModalConfig {
  return {
    title: I18N.viewTitle,
    width: 640,
    hideDefaultButtons: true,
    customButtons: [{ text: I18N.close, type: 'default', onClick: () => false }],
    fields: [
      { field: 'sapId', label: 'SAP ID', type: FormFieldType.INPUT, disabled: true },
      { field: 'phoneNo', label: I18N.phoneNo, type: FormFieldType.INPUT, disabled: true },
      { field: 'isValid', label: I18N.isValid, type: FormFieldType.SELECT, selectOptions: validOptions, disabled: true },
      { field: 'updateUserId', label: I18N.updateUserId, type: FormFieldType.INPUT, disabled: true },
      { field: 'updateDt', label: I18N.updateDt, type: FormFieldType.INPUT, disabled: true }
    ]
  };
}

export function getOutboundPhoneMappingAddFormConfig(
  phoneOptions: FormSelectOption[],
  taskCategoryOptions: FormSelectOption[]
): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: I18N.mappingAddTitle,
    width: 680,
    fields: [
      { field: 'phoneNo', label: I18N.phoneNo, type: FormFieldType.SELECT, required: true, selectOptions: phoneOptions },
      { field: 'taskCategoryId', label: I18N.taskCategoryId, type: FormFieldType.SELECT, required: true, selectOptions: taskCategoryOptions }
    ]
  };
}
