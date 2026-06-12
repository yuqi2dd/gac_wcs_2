import { TemplateRef } from '@angular/core';
import { AbstractControl, FormGroup, ValidatorFn, Validators } from '@angular/forms';

import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

const ILLEGAL_TEMPLATE_ID = /[~'!@#$%^&*()\-+=:]/;

const doubleByteLength = (value: string): number => {
  let len = 0;
  for (let i = 0; i < value.length; i += 1) {
    const code = value.charCodeAt(i);
    len += code < 27 || code > 126 ? 2 : 1;
  }
  return len;
};

export const templateIdValidator: ValidatorFn = (control: AbstractControl) => {
  const value = String(control.value ?? '').trim();
  if (!value) {
    return null;
  }
  if (value.length !== 8) {
    return { templateIdLength: true };
  }
  if (ILLEGAL_TEMPLATE_ID.test(value)) {
    return { templateIdIllegal: true };
  }
  return null;
};

export const templateNameValidator: ValidatorFn = (control: AbstractControl) => {
  const value = String(control.value ?? '').trim();
  if (!value) {
    return null;
  }
  if (value.length > 29) {
    return { templateNameLength: true };
  }
  return null;
};

export const templateContentValidator = (maxLength: number): ValidatorFn => (control: AbstractControl) => {
  const value = String(control.value ?? '').trim();
  if (!value) {
    return null;
  }
  if (doubleByteLength(value) > maxLength) {
    return { templateContentLength: true };
  }
  return null;
};

const normalizeFormValue = (formValue: Record<string, unknown>): Record<string, unknown> => ({
  contentTemplateId: String(formValue['contentTemplateId'] ?? '').trim(),
  contentTemplateName: String(formValue['contentTemplateName'] ?? '').trim(),
  contentTemplateNameEn: String(formValue['contentTemplateNameEn'] ?? '').trim(),
  contentTypeId: String(formValue['contentTypeId'] ?? '').trim(),
  msgTmpCode: String(formValue['msgTmpCode'] ?? '').trim(),
  contentTemplateDocument: String(formValue['contentTemplateDocument'] ?? '').trim(),
  contentTemplateDocumentEn: String(formValue['contentTemplateDocumentEn'] ?? '').trim()
});

export function getTextTemplateAddFormConfig(
  contentTypeOptions: Array<{ label: string; value: string }>,
  documentTemplate: TemplateRef<unknown>,
  documentEnTemplate: TemplateRef<unknown>,
  onContentTypeChange?: (value: string, form?: FormGroup) => void
): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增文本模板',
    width: 820,
    fields: [
      {
        field: 'contentTemplateId',
        label: '模板ID',
        type: FormFieldType.INPUT,
        required: true,
        validators: [Validators.required, templateIdValidator],
        validationMessages: {
          required: '请输入8位模板ID',
          templateIdLength: '模板ID长度必须为8',
          templateIdIllegal: '模板ID包含非法字符'
        }
      },
      {
        field: 'contentTypeId',
        label: '模板类型',
        type: FormFieldType.SELECT,
        required: true,
        validators: [Validators.required],
        selectOptions: contentTypeOptions,
        onChange: (value, form) => onContentTypeChange?.(value as string, form)
      },
      {
        field: 'contentTemplateName',
        label: '模板名称',
        type: FormFieldType.INPUT,
        required: true,
        validators: [Validators.required, templateNameValidator],
        validationMessages: {
          required: '请输入模板名称',
          templateNameLength: '模板名称长度不能超过29'
        }
      },
      {
        field: 'contentTemplateNameEn',
        label: '模板名称(英文)',
        type: FormFieldType.INPUT,
        validators: [templateNameValidator],
        validationMessages: {
          templateNameLength: '模板名称长度不能超过29'
        }
      },
      {
        field: 'msgTmpCode',
        label: '模板标识',
        type: FormFieldType.INPUT,
        validators: [Validators.maxLength(10)],
        validationMessages: {
          maxlength: '模板标识长度不能超过10'
        }
      },
      {
        field: 'contentTemplateDocument',
        label: '模板内容',
        type: FormFieldType.CUSTOM,
        required: true,
        validators: [Validators.required, templateContentValidator(500)],
        validationMessages: {
          required: '请输入模板内容',
          templateContentLength: '模板内容长度不能超过500（双字节）'
        },
        template: documentTemplate,
        textareaRows: { minRows: 4, maxRows: 10 }
      },
      {
        field: 'contentTemplateDocumentEn',
        label: '模板内容(英文)',
        type: FormFieldType.CUSTOM,
        validators: [templateContentValidator(500)],
        validationMessages: {
          templateContentLength: '模板内容长度不能超过500（双字节）'
        },
        template: documentEnTemplate,
        textareaRows: { minRows: 4, maxRows: 10 }
      }
    ],
    beforeSubmit: normalizeFormValue
  };
}

export function getTextTemplateEditFormConfig(
  contentTypeOptions: Array<{ label: string; value: string }>,
  documentTemplate: TemplateRef<unknown>,
  documentEnTemplate: TemplateRef<unknown>,
  onContentTypeChange?: (value: string, form?: FormGroup) => void
): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  const base = getTextTemplateAddFormConfig(contentTypeOptions, documentTemplate, documentEnTemplate, onContentTypeChange);
  return {
    ...base,
    title: '编辑文本模板',
    fields: base.fields.map(field => (field.field === 'contentTemplateId' ? { ...field, disabled: true } : field))
  };
}

export function getTextTemplateViewFormConfig(
  contentTypeOptions: Array<{ label: string; value: string }>,
  documentTemplate: TemplateRef<unknown>,
  documentEnTemplate: TemplateRef<unknown>
): FormModalConfig {
  return {
    title: '查看文本模板',
    width: 820,
    hideDefaultButtons: true,
    customButtons: [
      {
        text: '关闭',
        type: 'default',
        onClick: () => false
      }
    ],
    fields: getTextTemplateAddFormConfig(contentTypeOptions, documentTemplate, documentEnTemplate).fields.map(field =>{
      if (field.field === 'contentTemplateDocument') {
        return ({ ...field, type: FormFieldType.TEXTAREA, disabled: true })
      }else{
        return ({ ...field, disabled: true })
      }

    })
  };
}
