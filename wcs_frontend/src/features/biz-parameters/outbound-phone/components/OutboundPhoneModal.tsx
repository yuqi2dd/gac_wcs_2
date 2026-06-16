import {
  ModalForm,
  ProFormRadio,
  ProFormText,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  OutboundPhoneOption,
  OutboundPhoneRecord,
  OutboundPhoneSaveRequest,
} from '../types';

type OutboundPhoneModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<OutboundPhoneRecord>;
  validOptions: OutboundPhoneOption[];
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: OutboundPhoneSaveRequest) => Promise<void>;
};

export const OutboundPhoneModal: React.FC<OutboundPhoneModalProps> = ({
  mode,
  open,
  initialValues,
  validOptions,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<OutboundPhoneSaveRequest>
      title={mode === 'create' ? t('新增外呼号码配置') : t('编辑外呼号码配置')}
      open={open}
      initialValues={{
        isValid: validOptions[0]?.value ?? 'Y',
        ...initialValues,
      }}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 640,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit({
          ...values,
          phoneNo: values.phoneNo.trim(),
        });
        return true;
      }}
    >
      <ProFormText name="sapId" hidden />
      <ProFormText
        name="phoneNo"
        label={t('外呼号码')}
        rules={[
          { required: true, message: t('请输入外呼号码') },
          { pattern: /^\d{1,8}$/, message: t('外呼号码必须为1到8位数字') },
        ]}
      />
      <ProFormRadio.Group
        name="isValid"
        label={t('是否有效')}
        options={validOptions.map((item) => ({
          value: item.value,
          label: item.labelCn || item.labelEn || item.value,
        }))}
        rules={[{ required: true, message: t('请选择是否有效') }]}
      />
    </ModalForm>
  );
};
