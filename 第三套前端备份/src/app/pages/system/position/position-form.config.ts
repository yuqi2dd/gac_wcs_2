import { Validators } from '@angular/forms';
import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

function noChinesePatternValidator() {
  // 英文名字段不允许出现中文字符，避免中英文显示字段混用。
  return Validators.pattern(/^[^\u4E00-\u9FFF]*$/);
}

export function getPositionAddFormConfig(options?: {
  parentPositionId?: string | null;
  lockParent?: boolean;
}): FormModalConfig {
  const parentPositionId = options?.parentPositionId ?? '';
  const lockParent = options?.lockParent ?? false;

  return {
    title: '新增岗位',
    width: 720,
    submitText: '保存',
    fields: [
      {
        field: 'positionId',
        label: '岗位ID',
        type: FormFieldType.INPUT,
        required: true,
        placeholder: '岗位ID为10位',
        validators: [Validators.required, Validators.minLength(10), Validators.maxLength(10)]
      },
      {
        field: 'parentPositionId',
        label: '父岗位ID',
        type: FormFieldType.INPUT,
        required: true,
        initialValue: parentPositionId,
        disabled: lockParent,
        validators: [Validators.required]
      },
      {
        field: 'positionName',
        label: '岗位名称',
        type: FormFieldType.INPUT,
        required: true,
        validators: [Validators.required]
      },
      {
        field: 'positionNameEn',
        label: '岗位英文名称',
        type: FormFieldType.INPUT,
        validators: [noChinesePatternValidator()]
      },
      {
        field: 'positionDesc',
        label: '岗位描述',
        type: FormFieldType.INPUT,
      },
      {
        field: 'isOutsource',
        label: '是否外包',
        type: FormFieldType.RADIO,
        required: true,
        initialValue: 'N',
        radioOptions: [
          { label: '否', value: 'N' },
          { label: '是', value: 'Y' }
        ]
      }
    ],
    beforeSubmit: (formValue: Record<string, NzSafeAny>) => {
      const trim = (v: NzSafeAny) => String(v ?? '').trim();
      return {
        ...formValue,
        positionId: trim(formValue['positionId']),
        parentPositionId: trim(formValue['parentPositionId']),
        positionName: trim(formValue['positionName']),
        positionNameEn: trim(formValue['positionNameEn']),
        positionDesc: trim(formValue['positionDesc'])
      };
    }
  };
}

export function getPositionEditFormConfig(): FormModalConfig {
  return {
    title: '编辑岗位',
    width: 720,
    submitText: '保存',
    fields: [
      {
        field: 'positionId',
        label: '岗位ID',
        type: FormFieldType.INPUT,
        disabled: true
      },
      {
        field: 'parentPositionId',
        label: '父岗位ID',
        type: FormFieldType.INPUT,
        required: true,
        validators: [Validators.required]
      },
      {
        field: 'positionName',
        label: '岗位名称',
        type: FormFieldType.INPUT,
        required: true,
        validators: [Validators.required]
      },
      {
        field: 'positionNameEn',
        label: '岗位英文名称',
        type: FormFieldType.INPUT,
        validators: [noChinesePatternValidator()]
      },
      {
        field: 'positionDesc',
        label: '岗位描述',
        type: FormFieldType.INPUT,
      },
      {
        field: 'isOutsource',
        label: '是否外包',
        type: FormFieldType.RADIO,
        required: true,
        initialValue: 'N',
        radioOptions: [
          { label: '否', value: 'N' },
          { label: '是', value: 'Y' }
        ]
      }
    ],
    beforeSubmit: (formValue: Record<string, NzSafeAny>) => {
      const trim = (v: NzSafeAny) => String(v ?? '').trim();
      return {
        ...formValue,
        parentPositionId: trim(formValue['parentPositionId']),
        positionName: trim(formValue['positionName']),
        positionNameEn: trim(formValue['positionNameEn']),
        positionDesc: trim(formValue['positionDesc'])
      };
    }
  };
}
