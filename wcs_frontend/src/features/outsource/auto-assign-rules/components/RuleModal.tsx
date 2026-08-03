import {
  ModalForm,
  ProFormDatePicker,
  ProFormDigit,
  ProFormSelect,
  ProFormText,
} from '@ant-design/pro-components';
import dayjs from 'dayjs';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  AutoAssignRuleDto,
  AutoAssignRuleSaveRequest,
  OptionItem,
} from '../types';

type RuleModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<AutoAssignRuleDto>;
  placTypes: OptionItem[];
  weightConditions: OptionItem[];
  weightScopes: OptionItem[];
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: AutoAssignRuleSaveRequest) => Promise<void>;
};

const integerFieldProps = { precision: 0 };

/**
 * 自动派案规则新增/编辑弹窗。
 * 退案日期限制为明天及以后，与旧页面日期控件一致。
 */
export const RuleModal: React.FC<RuleModalProps> = ({
  mode,
  open,
  initialValues,
  placTypes,
  weightConditions,
  weightScopes,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<AutoAssignRuleSaveRequest & { id?: string }>
      title={mode === 'create' ? t('新增自动派案规则') : t('编辑自动派案规则')}
      open={open}
      initialValues={{
        ...initialValues,
        returnDate: initialValues?.returnDate || undefined,
      }}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 640,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        const returnDate =
          values.returnDate == null || values.returnDate === ''
            ? null
            : dayjs(values.returnDate).format('YYYY-MM-DD');
        await onSubmit({
          overdueDdStart: Number(values.overdueDdStart),
          overdueDdEnd: Number(values.overdueDdEnd),
          placType: values.placType,
          weightCondition: values.weightCondition,
          weightScope: values.weightScope,
          returnDate,
          assignFrequency: Number(values.assignFrequency),
        });
        return true;
      }}
    >
      {mode === 'edit' ? (
        <ProFormText name="id" label={t('规则编号')} disabled />
      ) : null}
      <ProFormDigit
        name="overdueDdStart"
        label={t('逾期天数始')}
        min={0}
        fieldProps={{ ...integerFieldProps, maxLength: 5 }}
        rules={[{ required: true, message: t('请输入逾期天数始') }]}
        extra={t('天')}
      />
      <ProFormDigit
        name="overdueDdEnd"
        label={t('逾期天数止')}
        min={0}
        fieldProps={{ ...integerFieldProps, maxLength: 5 }}
        rules={[{ required: true, message: t('请输入逾期天数止') }]}
        extra={t('天')}
      />
      <ProFormSelect
        name="weightCondition"
        label={t('权重条件')}
        options={weightConditions.map((item) => ({
          value: item.value,
          label: item.label,
        }))}
        rules={[{ required: true, message: t('请选择权重条件') }]}
      />
      <ProFormSelect
        name="placType"
        label={t('外包方式')}
        options={placTypes.map((item) => ({
          value: item.value,
          label: item.label,
        }))}
        rules={[{ required: true, message: t('请选择外包方式') }]}
      />
      <ProFormSelect
        name="weightScope"
        label={t('权重口径')}
        options={weightScopes.map((item) => ({
          value: item.value,
          label: item.label,
        }))}
        rules={[{ required: true, message: t('请选择权重口径') }]}
      />
      <ProFormDatePicker
        name="returnDate"
        label={t('退案日期')}
        fieldProps={{
          style: { width: '100%' },
          // 仅允许选择明天及以后
          disabledDate: (current) =>
            !!current && current.isBefore(dayjs().add(1, 'day'), 'day'),
        }}
        extra={t('可为空，必须大于当前日期')}
      />
      <ProFormDigit
        name="assignFrequency"
        label={t('派案频次')}
        min={1}
        fieldProps={{ ...integerFieldProps, maxLength: 3 }}
        rules={[{ required: true, message: t('请输入派案频次') }]}
        extra={t(
          '必填，单位：次。从当月1号开始，每隔N次派案一次。如频次=2，则1、3、5号派案；频次=5，则1、6、11号派案',
        )}
      />
    </ModalForm>
  );
};
