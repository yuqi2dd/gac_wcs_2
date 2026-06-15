import { Validators } from '@angular/forms';

import { FormFieldType, FormModalConfig, FormRadioOption } from '@shared/components/form-modal/form-modal.types';

const YES_NO_OPTIONS: FormRadioOption[] = [
  { label: '是', value: 'Y' },
  { label: '否', value: 'N' }
];

const CASE_TYPE_OPTIONS: FormRadioOption[] = [
  { label: '电话催收', value: 'blPhoneColl' },
  { label: '实地催收', value: 'blFieldColl' },
  { label: '外包', value: 'blOutsrColl' },
  { label: '诉讼', value: 'blLitigColl' },
  { label: '车辆处置', value: 'blRepossCol' },
  { label: '信息修复', value: 'blInfRepair' },
  { label: '其他', value: 'blOtherBowl' },
  { label: '待核销', value: 'blPreWrtoff' }
];

export const COLLECTION_CASE_TYPE_FIELDS = CASE_TYPE_OPTIONS.map(option => option.value);

export function getCollectionCodeAddFormConfig(): FormModalConfig {
  return {
    title: '新增催收代码',
    width: 760,
    submitText: '保存',
    fields: [
      {
        field: 'collectionCodeId',
        label: '催收代码',
        type: FormFieldType.INPUT,
        required: true,
        validators: [Validators.required, Validators.minLength(8), Validators.maxLength(8), Validators.pattern(/^[A-Za-z0-9]{8}$/)]
      },
      {
        field: 'collectionCodeName',
        label: '催收代码名称',
        type: FormFieldType.INPUT,
        required: true,
        validators: [Validators.required, Validators.maxLength(15)]
      },
      {
        field: 'collectionCodeComment',
        label: '催收代码备注',
        type: FormFieldType.TEXTAREA,
        required: true,
        validators: [Validators.required, Validators.maxLength(60)],
        textareaRows: { minRows: 2, maxRows: 4 }
      },
      {
        field: 'isEffectable',
        label: '是否有效',
        type: FormFieldType.SELECT,
        required: true,
        initialValue: 'Y',
        selectOptions: YES_NO_OPTIONS
      },
      {
        field: 'isPtpAmount',
        label: '是否具有承诺金额属性',
        type: FormFieldType.SELECT,
        required: true,
        initialValue: 'N',
        selectOptions: YES_NO_OPTIONS
      },
      {
        field: 'appointmentDay',
        label: '约会天数',
        type: FormFieldType.NUMBER,
        required: true,
        initialValue: 0,
        validators: [Validators.required, Validators.min(0)],
        numberConfig: { min: 0, step: 1, precision: 0 }
      },
      {
        field: 'caseTypeFlags',
        label: '所属案件类型',
        type: FormFieldType.CHECKBOX,
        checkboxOptions: CASE_TYPE_OPTIONS,
        checkboxSelectAll: true,
        checkboxSelectAllLabel: '全选'
      }
    ]
  };
}

export function getCollectionCodeEditFormConfig(): FormModalConfig {
  return {
    ...getCollectionCodeAddFormConfig(),
    title: '编辑催收代码',
    fields: getCollectionCodeAddFormConfig().fields.map(field =>
      field.field === 'collectionCodeId' ? { ...field, disabled: true } : field
    )
  };
}

export function getCollectionCodeViewFormConfig(): FormModalConfig {
  return {
    title: '催收代码详情',
    width: 760,
    hideDefaultButtons: true,
    customButtons: [
      {
        text: '返回',
        type: 'default',
        onClick: () => false
      }
    ],
    fields: [
      { field: 'collectionCodeId', label: '催收代码', type: FormFieldType.INPUT, disabled: true },
      { field: 'collectionCodeNameI18N', label: '催收代码名称', type: FormFieldType.INPUT, disabled: true },
      { field: 'collectionCodeCommentI18N', label: '催收代码备注', type: FormFieldType.TEXTAREA, disabled: true, textareaRows: { minRows: 2, maxRows: 4 } },
      { field: 'isEffectable', label: '是否有效', type: FormFieldType.SELECT, disabled: true, selectOptions: YES_NO_OPTIONS },
      { field: 'isPtpAmount', label: '是否具有承诺金额属性', type: FormFieldType.SELECT, disabled: true, selectOptions: YES_NO_OPTIONS },
      { field: 'appointmentDay', label: '约会天数', type: FormFieldType.NUMBER, disabled: true },
      { field: 'caseTypeFlags', label: '所属案件类型', type: FormFieldType.CHECKBOX, disabled: true, checkboxOptions: CASE_TYPE_OPTIONS },
      { field: 'modifyUser', label: '更新用户', type: FormFieldType.INPUT, disabled: true },
      { field: 'modifyDatetime', label: '更新时间', type: FormFieldType.INPUT, disabled: true }
    ]
  };
}
