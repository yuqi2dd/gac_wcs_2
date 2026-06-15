import { Validators } from '@angular/forms';

import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';

export function getPortfolioRateEditFormConfig(): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    title: '编辑Portfolio频率设置',
    width: 520,
    submitText: '保存',
    cancelText: '返回',
    fields: [
      { field: 'caseTypeNameI18N', label: '催收阶段', type: FormFieldType.INPUT, disabled: true },
      {
        field: 'pflFreq',
        label: '频率（天数）',
        type: FormFieldType.NUMBER,
        required: true,
        validators: [Validators.required, Validators.min(1), Validators.max(999)],
        numberConfig: { min: 1, max: 999, step: 1, precision: 0 }
      }
    ]
  };
}
