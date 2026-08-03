import {
  ModalForm,
  ProFormDigit,
  ProFormSelect,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  CommissionRateDto,
  CommissionRateOption,
  CommissionRateSaveRequest,
} from '../types';

type CommissionRateModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<CommissionRateDto>;
  agents: CommissionRateOption[];
  placTypes: CommissionRateOption[];
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: CommissionRateSaveRequest) => Promise<void>;
};

/**
 * 佣金计算基数新增/编辑弹窗。
 * 校验天数与费率为数字，费率不得为负。
 */
export const CommissionRateModal: React.FC<CommissionRateModalProps> = ({
  mode,
  open,
  initialValues,
  agents,
  placTypes,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<CommissionRateSaveRequest>
      title={t(mode === 'create' ? '新增佣金计算基数' : '编辑佣金计算基数')}
      open={open}
      initialValues={
        mode === 'create' ? { placType: 'C', ...initialValues } : initialValues
      }
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 640,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        // 编辑时保留主键，避免表单未回传 id
        await onSubmit({
          ...values,
          id: mode === 'edit' ? initialValues?.id : values.id,
        });
        return true;
      }}
    >
      <ProFormSelect
        name="agentId"
        label={t('外包公司')}
        options={agents.map((item) => ({
          value: item.value,
          label: item.label,
        }))}
        rules={[{ required: true, message: t('请选择外包公司') }]}
        showSearch
      />
      <ProFormSelect
        name="placType"
        label={t('外包类型')}
        options={placTypes.map((item) => ({
          value: item.value,
          label: item.label,
        }))}
        rules={[{ required: true, message: t('请选择外包类型') }]}
      />
      <ProFormDigit
        name="overdueMin"
        label={t('委托当天的逾期天数（大于）')}
        rules={[
          { required: true, message: t('委托当天的逾期天数范围必须为数字') },
        ]}
        fieldProps={{ precision: 0 }}
      />
      <ProFormDigit
        name="overdueMax"
        label={t('委托当天的逾期天数（小于）')}
        rules={[
          { required: true, message: t('委托当天的逾期天数范围必须为数字') },
        ]}
        fieldProps={{ precision: 0 }}
      />
      <ProFormDigit
        name="repossMin"
        label={t('收回款项/控制车辆的天数（大于）')}
        rules={[
          {
            required: true,
            message: t('收回款项/控制车辆的天数范围必须为数字'),
          },
        ]}
        fieldProps={{ precision: 0 }}
      />
      <ProFormDigit
        name="repossMax"
        label={t('收回款项/控制车辆的天数（小于）')}
        rules={[
          {
            required: true,
            message: t('收回款项/控制车辆的天数范围必须为数字'),
          },
        ]}
        fieldProps={{ precision: 0 }}
      />
      <ProFormDigit
        name="commissionRate"
        label={t('外包费率(%)')}
        rules={[
          { required: true, message: t('外包费率必须为数字') },
          {
            validator: async (_: unknown, value: unknown) => {
              if (value != null && Number(value) < 0) {
                throw new Error(t('外包费率必须大于0！'));
              }
            },
          },
        ]}
        fieldProps={{ precision: 2, addonAfter: '%' }}
      />
    </ModalForm>
  );
};
