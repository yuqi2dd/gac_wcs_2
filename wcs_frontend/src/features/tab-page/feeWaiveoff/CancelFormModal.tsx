import { ModalForm, ProFormTextArea } from '@ant-design/pro-components';
import type { FormInstance } from 'antd';
import React from 'react';
import { useTranslation } from 'react-i18next';

export type CancelModalValues = {
  reason?: string;
};

export type CancelFormModalProps = {
  open: boolean;
  form: FormInstance<CancelModalValues>;
  saving: boolean;
  onClose: () => void;
  onSubmit: (values: CancelModalValues) => Promise<boolean | void>;
};

export const CancelFormModal: React.FC<CancelFormModalProps> = ({
  open,
  form,
  saving,
  onClose,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<CancelModalValues>
      form={form}
      open={open}
      title={t('取消减免申请')}
      modalProps={{
        destroyOnClose: true,
        onCancel: onClose,
      }}
      onOpenChange={(visible) => {
        if (!visible) {
          onClose();
        }
      }}
      loading={saving}
      onFinish={onSubmit}
    >
      <ProFormTextArea
        name="reason"
        label={t('取消原因')}
        rules={[{ required: true, message: t('请输入取消原因') }]}
        fieldProps={{ rows: 4, maxLength: 500, showCount: true }}
      />
    </ModalForm>
  );
};
