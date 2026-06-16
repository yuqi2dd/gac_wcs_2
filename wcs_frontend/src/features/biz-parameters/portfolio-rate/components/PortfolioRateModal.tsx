import {
  ModalForm,
  ProFormDigit,
  ProFormText,
} from '@ant-design/pro-components';
import React from 'react';
import type { RuleObject } from 'antd/es/form';
import { useTranslation } from 'react-i18next';
import type {
  PortfolioFreqDto,
  PortfolioFreqUpdateRequest,
} from '../types';

type PortfolioRateModalProps = {
  open: boolean;
  initialValues?: Partial<PortfolioFreqDto>;
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: PortfolioFreqUpdateRequest) => Promise<void>;
};

export const PortfolioRateModal: React.FC<PortfolioRateModalProps> = ({
  open,
  initialValues,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<PortfolioFreqUpdateRequest>
      title={t('编辑Portfolio频率设置')}
      open={open}
      initialValues={initialValues}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 520,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit({
          caseTypeId: String(values.caseTypeId),
          pflFreq: Number(values.pflFreq),
        });
        return true;
      }}
    >
      <ProFormText
        name="caseTypeId"
        label={t('催收阶段ID')}
        disabled
        rules={[{ required: true, message: t('缺少催收阶段ID') }]}
      />
      <ProFormText
        name="caseTypeNameI18N"
        label={t('催收阶段')}
        disabled
        rules={[{ required: true, message: t('缺少催收阶段') }]}
      />
      <ProFormDigit
        name="pflFreq"
        label={t('频率（天数）')}
        min={0}
        precision={0}
        fieldProps={{ precision: 0 }}
        rules={[
          { required: true, message: t('请输入频率（天数）') },
          {
            validator: async (_rule: RuleObject, value: unknown) => {
              if (
                value === undefined ||
                value === null ||
                !Number.isInteger(Number(value))
              ) {
                throw new Error(t('频率（天数）必须为整数'));
              }
            },
          },
        ]}
      />
    </ModalForm>
  );
};
