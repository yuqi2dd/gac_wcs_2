import {
  ModalForm,
  ProFormDigit,
  ProFormSelect,
  ProFormText,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  EtChargeRuleCreateRequest,
  EtChargeRuleDto,
  EtChargeRuleUpdateRequest,
} from '../types';

type EtChargeRuleModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<EtChargeRuleDto>;
  onOpenChange: (open: boolean) => void;
  onSubmit: (
    values: EtChargeRuleCreateRequest | EtChargeRuleUpdateRequest,
  ) => Promise<void>;
};

const integerFieldProps = { precision: 0 };

export const EtChargeRuleModal: React.FC<EtChargeRuleModalProps> = ({
  mode,
  open,
  initialValues,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<EtChargeRuleCreateRequest | EtChargeRuleUpdateRequest>
      title={
        mode === 'create'
          ? t('新增提前还款补偿金比例规则')
          : t('编辑提前还款补偿金比例规则')
      }
      open={open}
      initialValues={initialValues}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 720,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit(values);
        return true;
      }}
    >
      {mode === 'edit' ? <ProFormText name="id" hidden /> : null}
      <ProFormSelect
        name="etConfigType"
        label={t('补偿金类型')}
        options={[
          { value: '1', label: t('补偿金') },
          { value: '2', label: t('补偿金参考') },
        ]}
        rules={[{ required: true, message: t('请选择补偿金类型') }]}
      />
      <ProFormDigit
        name="priorityId"
        label={t('优先级别')}
        min={0}
        fieldProps={integerFieldProps}
        rules={[{ required: true, message: t('请输入优先级别') }]}
      />
      <ProFormDigit
        name="rentalIdStart"
        label={t('实际已还款期数-开始')}
        min={0}
        fieldProps={integerFieldProps}
      />
      <ProFormDigit
        name="rentalIdEnd"
        label={t('实际已还款期数-结束')}
        min={0}
        fieldProps={integerFieldProps}
      />
      <ProFormDigit
        name="customerRteStart"
        label={t('客户利率-开始(%)')}
        min={0}
      />
      <ProFormDigit
        name="customerRteEnd"
        label={t('客户利率-结束(%)')}
        min={0}
      />
      <ProFormDigit
        name="overdueDdStart"
        label={t('逾期天数-开始')}
        min={0}
        fieldProps={integerFieldProps}
      />
      <ProFormDigit
        name="overdueDdEnd"
        label={t('逾期天数-结束')}
        min={0}
        fieldProps={integerFieldProps}
      />
      <ProFormText
        name="requestStatusDsc"
        label={t('合同状态')}
        fieldProps={{ maxLength: 100 }}
      />
      <ProFormText
        name="financialProductNme"
        label={t('金融产品名称')}
        fieldProps={{ maxLength: 100 }}
      />
      <ProFormDigit
        name="etChargePercentage"
        label={t('ET违约金的计算比例(%)')}
        min={0}
        rules={[
          { required: true, message: t('请输入ET违约金的计算比例(%)') },
        ]}
      />
      <ProFormText
        name="remark"
        label={t('备注')}
        fieldProps={{ maxLength: 120 }}
      />
    </ModalForm>
  );
};
