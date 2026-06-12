import { Validators } from '@angular/forms';

import { FormFieldType, FormModalConfig } from '@shared/components/form-modal/form-modal.types';
import { FormGroup } from '@angular/forms';

function normalizeFormValue(formValue: Record<string, unknown>): Record<string, unknown> {
  const next = { ...formValue };
  next['reportNumber'] = String(next['reportNumber'] ?? '').trim();
  next['reportName'] = String(next['reportName'] ?? '').trim();
  next['reportCategoryId'] = String(next['reportCategoryId'] ?? '').trim();
  next['reportTypeId'] = String(next['reportTypeId'] ?? '').trim();
  next['reportPeriod'] = String(next['reportPeriod'] ?? '').trim();
  next['sqlKey'] = String(next['sqlKey'] ?? '').trim();
  next['rpSqlContent'] = String(next['rpSqlContent'] ?? '').trim();
  next['isSuccess'] = Number(next['isSuccess'] ?? 0);
  return next;
}

export function getReportDefineAddFormConfig(
  reportCategoryOptions: Array<{ label: string; value: string }>,
  reportTypeOptions: Array<{ label: string; value: string }>,
  onReportCategoryChange?: (value: string, form?: FormGroup) => void
): Omit<FormModalConfig, 'isEditMode'> {
  return {
    title: '新增报表实体定义',
    width: 800,
    fields: [
      {
        field: 'reportNumber',
        label: '报表代码',
        type: FormFieldType.INPUT,
        required: true,
        validators: [Validators.required, Validators.minLength(8), Validators.maxLength(8)],
        validationMessages: {
          required: '报表代码必须为8位',
          minlength: '报表代码必须为8位',
          maxlength: '报表代码必须为8位'
        }
      },
      {
        field: 'reportCategoryId',
        label: '报表大类',
        type: FormFieldType.SELECT,
        required: true,
        validators: [Validators.required],
        selectOptions: reportCategoryOptions,
        onChange: (value, form) => onReportCategoryChange?.(value as string, form)
      },
      {
        field: 'reportTypeId',
        label: '报表类型',
        type: FormFieldType.SELECT,
        required: true,
        validators: [Validators.required],
        selectOptions: reportTypeOptions
      },
      {
        field: 'reportName',
        label: '报表名称',
        type: FormFieldType.INPUT,
        required: true,
        validators: [Validators.required]
      },
      {
        field: 'reportPeriod',
        label: '报表周期',
        type: FormFieldType.INPUT
      },
      {
        field: 'sqlKey',
        label: 'SQL键值',
        type: FormFieldType.INPUT
      },
      {
        field: 'isSuccess',
        label: '是否导出成功',
        type: FormFieldType.SELECT,
        required: true,
        validators: [Validators.required],
        selectOptions: [
          { label: 'No', value: 0 },
          { label: 'Yes', value: 1 }
        ]
      },
      {
        field: 'rpSqlContent',
        label: 'SQL内容',
        type: FormFieldType.TEXTAREA,
        required: true,
        validators: [Validators.required],
        textareaRows: { minRows: 4, maxRows: 10 }
      }
    ],
    beforeSubmit: normalizeFormValue
  };
}

export function getReportDefineEditFormConfig(
  reportCategoryOptions: Array<{ label: string; value: string }>,
  reportTypeOptions: Array<{ label: string; value: string }>,
  onReportCategoryChange?: (value: string, form?: FormGroup) => void
): Omit<FormModalConfig, 'isEditMode' | 'initialData'> {
  return {
    ...getReportDefineAddFormConfig(reportCategoryOptions, reportTypeOptions, onReportCategoryChange),
    title: '编辑报表实体定义',
    fields: getReportDefineAddFormConfig(reportCategoryOptions, reportTypeOptions, onReportCategoryChange).fields.map(field =>
      field.field === 'reportNumber' ? { ...field, disabled: true } : field
    )
  };
}

export function getReportDefineViewFormConfig(
  reportCategoryOptions: Array<{ label: string; value: string }>,
  reportTypeOptions: Array<{ label: string; value: string }>
): FormModalConfig {
  return {
    title: '查看报表实体定义',
    width: 800,
    hideDefaultButtons: true,
    customButtons: [
      {
        text: '关闭',
        type: 'default',
        onClick: () => false
      }
    ],
    fields: getReportDefineAddFormConfig(reportCategoryOptions, reportTypeOptions).fields.map(field => ({ ...field, disabled: true }))
  };
}
