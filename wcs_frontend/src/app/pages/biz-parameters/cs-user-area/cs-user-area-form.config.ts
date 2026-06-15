import { FormGroup, Validators } from '@angular/forms';

import { FormFieldType, FormModalConfig, FormSelectOption } from '@shared/components/form-modal/form-modal.types';

import { CsUserAreaOption } from './cs-user-area.service';

export interface CsUserAreaFormOptions {
  positions: CsUserAreaOption[];
  users: CsUserAreaOption[];
  areas: CsUserAreaOption[];
  taskCategories: CsUserAreaOption[];
  types: CsUserAreaOption[];
  outsourceLitigaFlags: CsUserAreaOption[];
}

export function buildCsUserAreaAddFormConfig(
  options: CsUserAreaFormOptions,
  onPositionChange: (positionId: string, form?: FormGroup) => void
): FormModalConfig {
  return {
    title: '新增专员区域映射',
    width: 760,
    submitText: '保存',
    fields: [
      {
        field: 'taskCategory',
        label: '专员类型',
        type: FormFieldType.SELECT,
        required: true,
        selectOptions: toSelectOptions(options.taskCategories)
      },
      {
        field: 'positionId',
        label: '岗位',
        type: FormFieldType.SELECT,
        required: true,
        selectOptions: toSelectOptions(options.positions),
        onChange: (value, form) => {
          onPositionChange(String(value ?? ''), form);
        }
      },
      {
        field: 'userId',
        label: '用户',
        type: FormFieldType.SELECT,
        required: true,
        selectOptions: toSelectOptions(options.users)
      },
      {
        field: 'areaCode',
        label: '区域',
        type: FormFieldType.SELECT,
        required: true,
        selectOptions: toSelectOptions(options.areas)
      },
      {
        field: 'type',
        label: '类型',
        type: FormFieldType.SELECT,
        required: true,
        selectOptions: toSelectOptions(options.types)
      },
      {
        field: 'outsourceLitigaFlag',
        label: '外包诉讼标识',
        type: FormFieldType.SELECT,
        required: true,
        selectOptions: toSelectOptions(options.outsourceLitigaFlags)
      },
      {
        field: 'odDaysStart',
        label: '逾期天数起始值',
        type: FormFieldType.NUMBER,
        required: true,
        validators: [Validators.required, Validators.min(0)],
        numberConfig: { min: 0, step: 1, precision: 0 }
      },
      {
        field: 'odDaysEnd',
        label: '逾期天数结束值',
        type: FormFieldType.NUMBER,
        required: true,
        validators: [Validators.required, Validators.min(1)],
        numberConfig: { min: 1, step: 1, precision: 0 }
      }
    ]
  };
}

export function buildCsUserAreaEditFormConfig(detail: CsUserAreaFormOptions): FormModalConfig {
  return {
    ...buildCsUserAreaAddFormConfig(detail, () => {}),
    title: '编辑专员区域映射',
    fields: buildCsUserAreaAddFormConfig(detail, () => {}).fields.map(field =>
      field.field === 'odDaysStart' || field.field === 'odDaysEnd' ? field : { ...field, disabled: true }
    )
  };
}

function toSelectOptions(options: CsUserAreaOption[]): FormSelectOption[] {
  return options.map(option => ({
    value: option.value,
    label: option.labelI18N || option.labelCn || option.labelEn || option.value
  }));
}
