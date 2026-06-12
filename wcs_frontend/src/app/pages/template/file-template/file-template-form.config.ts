import { TemplateRef } from '@angular/core';
import { AbstractControl, ValidatorFn, Validators } from '@angular/forms';

import { templateIdValidator, templateNameValidator } from '@app/pages/template/text-template/text-template-form.config';
import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

import { NzUploadFile } from 'ng-zorro-antd/upload';

const MAX_FILE_SIZE_MB = 35;
const ALLOWED_EXTENSIONS = ['.doc', '.docx'];

const normalizeFileValue = (value: unknown): File | null => {
  if (!value) {
    return null;
  }
  const uploadFile = value as NzUploadFile;
  const origin = uploadFile.originFileObj as File | undefined;
  return (origin ?? (value as File)) || null;
};

export const templateFileValidator: ValidatorFn = (control: AbstractControl) => {
  const file = normalizeFileValue(control.value);
  if (!file) {
    return null;
  }
  const fileName = (file.name || '').toLowerCase();
  if (!ALLOWED_EXTENSIONS.some(ext => fileName.endsWith(ext))) {
    return { templateFileType: true };
  }
  const sizeInMB = (file.size || 0) / (1024 * 1024);
  if (sizeInMB > MAX_FILE_SIZE_MB) {
    return { templateFileSize: true };
  }
  return null;
};

const normalizeFormValue = (formValue: Record<string, unknown>): Record<string, unknown> => ({
  templateCode: String(formValue['templateCode'] ?? '').trim(),
  templateName: String(formValue['templateName'] ?? '').trim(),
  templateType: String(formValue['templateType'] ?? '').trim(),
  file: formValue['file']
});

export function getFileTemplateAddFormConfig(
  contentTypeOptions: Array<{ label: string; value: string }>,
  fileUploadTemplate: TemplateRef<unknown>
): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增文档模板',
    width: 720,
    beforeSubmit: normalizeFormValue,
    fields: [
      {
        field: 'templateCode',
        label: '模板编号',
        type: FormFieldType.INPUT,
        required: true,
        validators: [Validators.required, templateIdValidator],
        validationMessages: {
          required: '请输入8位模板编号',
          templateIdLength: '模板编号必须为8位',
          templateIdIllegal: '模板编号包含非法字符'
        }
      },
      {
        field: 'templateType',
        label: '模板类型',
        type: FormFieldType.SELECT,
        required: true,
        validators: [Validators.required],
        selectOptions: contentTypeOptions,
        validationMessages: {
          required: '请选择模板类型'
        }
      },
      {
        field: 'templateName',
        label: '模板名称',
        type: FormFieldType.INPUT,
        required: true,
        validators: [Validators.required, templateNameValidator],
        validationMessages: {
          required: '请输入模板名称',
          templateNameLength: '模板名称长度不能超过30'
        }
      },
      {
        field: 'file',
        label: '模板文件',
        type: FormFieldType.CUSTOM,
        required: true,
        validators: [Validators.required, templateFileValidator],
        validationMessages: {
          required: '请选择模板文件',
          templateFileType: '仅支持 .doc/.docx 文件',
          templateFileSize: '文件大小不能超过35MB'
        },
        template: fileUploadTemplate
      }
    ]
  };
}

export function getFileTemplateReuploadFormConfig(
  contentTypeOptions: Array<{ label: string; value: string }>,
  fileUploadTemplate: TemplateRef<unknown>
): Omit<FormModalConfig, 'isEditMode'> {
  const base = getFileTemplateAddFormConfig(contentTypeOptions, fileUploadTemplate);
  return {
    ...base,
    title: '重新上传文档模板',
    fields: base.fields.map(field =>
      ['templateCode', 'templateName', 'templateType'].includes(field.field)
        ? { ...field, disabled: true }
        : field
    )
  };
}
