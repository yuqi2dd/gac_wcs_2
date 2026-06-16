import {
  ModalForm,
  ProFormDigit,
  ProFormSelect,
  ProFormText,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type { AgentRateDto, AgentRateOption, AgentRateSaveRequest } from '../types';

type AgentRateModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<AgentRateDto>;
  agents: AgentRateOption[];
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: AgentRateSaveRequest) => Promise<void>;
};

const rateFields = [
  ['rateFirst', '一手费率'],
  ['rateSecond', '二手费率'],
  ['rateThird', '三手费率'],
  ['rateFour', '四手费率'],
  ['rateFive', '五手费率'],
  ['rateSix', '六手费率'],
  ['rateSeven', '七手费率'],
  ['rateEight', '八手费率'],
] as const;

export const AgentRateModal: React.FC<AgentRateModalProps> = ({
  mode,
  open,
  initialValues,
  agents,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<AgentRateSaveRequest>
      title={t(mode === 'create' ? '新增外包公司费率' : '编辑外包公司费率')}
      open={open}
      initialValues={initialValues}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 700,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit(values);
        return true;
      }}
    >
      {mode === 'create' ? (
        <ProFormSelect
          name="agentId"
          label={t('外包公司')}
          options={agents.map((item) => ({
            value: item.value,
            label: item.label,
          }))}
          rules={[{ required: true, message: t('请选择外包公司') }]}
        />
      ) : (
        <>
          <ProFormText name="agentId" label={t('外包公司ID')} disabled />
          <ProFormText name="agentName" label={t('外包公司名称')} disabled />
        </>
      )}
      {rateFields.map(([name, label]) => (
        <ProFormDigit
          key={name}
          name={name}
          label={t(label)}
          min={0}
          fieldProps={{ precision: 4 }}
        />
      ))}
    </ModalForm>
  );
};
