import { FormModalConfig, FormFieldType } from '@shared/components/form-modal/form-modal.types';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

/**
 * 地址确认状态选项
 */
export const ADDRESS_CONFIRM_OPTIONS = [
  { label: '有效', value: 'valid' },
  { label: '无效', value: 'invalid' }
];

/**
 * 欺诈标识选项
 */
export const FRAUD_CODE_OPTIONS = [
  { label: '团伙欺诈', value: 'group_fraud' },
  { label: '虚假申请', value: 'fake_applications' },
  { label: '虚假认证', value: 'fake_certification' },
  { label: '虚假身份', value: 'fake_authentication' },
  { label: '非借款人本人', value: 'not_borrower' },
  { label: '风险提示', value: 'risk_reminder' }
];

/**
 * 敏感客户群标识选项
 */
export const SENSITIVE_CLIENT_OPTIONS = [
  { label: 'P2P从业人员', value: 'p2p_employee_edit' },
  { label: 'P2P从业人员亲属', value: 'p2p_relatives' },
  { label: '有投诉倾向', value: 'complain' },
  { label: '涉黑/涉刑', value: 'criminal' },
  { label: '涉法/涉诉', value: 'legal' },
  { label: '律师', value: 'lawyer' },
  { label: '敏感人群', value: 'sensitive_group' }
];

/**
 * 多头负载标识选项
 */
export const MULTI_LOAD_OPTIONS = [
  { label: '亲属代偿', value: 'debt_to_relatives' },
  { label: '银行贷款', value: 'bank_loan' },
  { label: 'P2P借贷', value: 'p2p' },
  { label: '多头借贷', value: 'multiple_loan' },
  { label: '中介代办', value: 'agent_secued' },
  { label: '失信', value: 'lost_credit' }
];

/**
 * 逾期原因标识选项
 */
export const OVERDUE_REASON_OPTIONS = [
  { label: '无还款能力', value: 'no_repayment_capability' },
  { label: '无还款意愿', value: 'not_willing_to_repay' },
  { label: '存有争议', value: 'dispute' },
  { label: '欺诈', value: 'fraud' },
  { label: '其他', value: 'other' }
];

/**
 * 是否白名单选项
 */
export const WHITE_LIST_OPTIONS = [
  { label: '否', value: 'N' },
  { label: '是', value: 'Y' }
];

/**
 * 案件标识表单配置（可编辑）
 */
export function getCaseTagFormConfig(): FormModalConfig {
  return {
    title: '案件标识',
    layout: 'horizontal',
    defaultLabelSpan: 3,
    defaultControlSpan: 24,
    width: 1200,
    fields: [
      // 地址类标识（当事人）
      {
        field: 'homeAddressStatus',
        label: '家庭地址',
        type: FormFieldType.RADIO,
        required: false,
        radioOptions: ADDRESS_CONFIRM_OPTIONS
      },
      {
        field: 'unitAddressStatus',
        label: '单位地址',
        type: FormFieldType.RADIO,
        required: false,
        radioOptions: ADDRESS_CONFIRM_OPTIONS
      },
      {
        field: 'permanentAddressStatus',
        label: '户籍地址',
        type: FormFieldType.RADIO,
        required: false,
        radioOptions: ADDRESS_CONFIRM_OPTIONS
      },
      // 欺诈标识
      {
        field: 'fraudCodes',
        label: '欺诈标识',
        type: FormFieldType.CHECKBOX,
        required: false,
        checkboxOptions: FRAUD_CODE_OPTIONS
      },
      // 敏感客户群标识
      {
        field: 'sensitiveClient',
        label: '敏感客户群标识',
        type: FormFieldType.RADIO,
        required: false,
        radioOptions: SENSITIVE_CLIENT_OPTIONS
      },
      // 多头负载标识
      {
        field: 'multiLoadCodes',
        label: '多头负载标识',
        type: FormFieldType.CHECKBOX,
        required: false,
        checkboxOptions: MULTI_LOAD_OPTIONS
      },
      // 逾期原因标识
      {
        field: 'overdueReason',
        label: '逾期原因标识',
        type: FormFieldType.RADIO,
        required: false,
        radioOptions: OVERDUE_REASON_OPTIONS
      },
      // 是否白名单
      {
        field: 'whiteList',
        label: '是否白名单',
        type: FormFieldType.RADIO,
        required: false,
        radioOptions: WHITE_LIST_OPTIONS
      }
    ],
    submitText: '确认',
    cancelText: '取消',
    beforeSubmit: (formValue: Record<string, NzSafeAny>) => {
      return {
        ...formValue,
        creator: 'current_user',
        createTime: new Date().toISOString()
      };
    }
  };
}

/**
 * 案件标识表单配置（只读/禁用）
 * 用于在 tab 页中展示不可编辑的案件标识信息
 */
export function getCaseTagReadOnlyFormConfig(): FormModalConfig {
  return {
    title: '案件标识',
    layout: 'horizontal',
    defaultLabelSpan: 3,
    defaultControlSpan: 24,
    width: 1200,
    hideDefaultButtons: true, // 隐藏提交和取消按钮
    fields: [
      // 地址类标识（当事人）
      {
        field: 'homeAddressStatus',
        label: '家庭地址',
        type: FormFieldType.RADIO,
        required: false,
        disabled: true,
        radioOptions: ADDRESS_CONFIRM_OPTIONS
      },
      {
        field: 'unitAddressStatus',
        label: '单位地址',
        type: FormFieldType.RADIO,
        required: false,
        disabled: true,
        radioOptions: ADDRESS_CONFIRM_OPTIONS
      },
      {
        field: 'permanentAddressStatus',
        label: '户籍地址',
        type: FormFieldType.RADIO,
        required: false,
        disabled: true,
        radioOptions: ADDRESS_CONFIRM_OPTIONS
      },
      // 欺诈标识
      {
        field: 'fraudCodes',
        label: '欺诈标识',
        type: FormFieldType.CHECKBOX,
        required: false,
        disabled: true,
        checkboxOptions: FRAUD_CODE_OPTIONS
      },
      // 敏感客户群标识
      {
        field: 'sensitiveClient',
        label: '敏感客户群标识',
        type: FormFieldType.RADIO,
        required: false,
        disabled: true,
        radioOptions: SENSITIVE_CLIENT_OPTIONS
      },
      // 多头负载标识
      {
        field: 'multiLoadCodes',
        label: '多头负载标识',
        type: FormFieldType.CHECKBOX,
        required: false,
        disabled: true,
        checkboxOptions: MULTI_LOAD_OPTIONS
      },
      // 逾期原因标识
      {
        field: 'overdueReason',
        label: '逾期原因标识',
        type: FormFieldType.RADIO,
        required: false,
        disabled: true,
        radioOptions: OVERDUE_REASON_OPTIONS
      },
      // 是否白名单
      {
        field: 'whiteList',
        label: '是否白名单',
        type: FormFieldType.RADIO,
        required: false,
        disabled: true,
        radioOptions: WHITE_LIST_OPTIONS
      }
    ]
  };
}
