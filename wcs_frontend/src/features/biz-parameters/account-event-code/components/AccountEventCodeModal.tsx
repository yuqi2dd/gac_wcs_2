import { ModalForm, ProFormText } from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  AccountEventCodeDto,
  AccountEventCodeSaveRequest,
} from '../types';

type AccountEventCodeModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<AccountEventCodeDto>;
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: AccountEventCodeSaveRequest) => Promise<void>;
};

export const AccountEventCodeModal: React.FC<AccountEventCodeModalProps> = ({
  mode,
  open,
  initialValues,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<AccountEventCodeSaveRequest>
      title={mode === 'create' ? t('新增会计事件配置') : t('编辑会计事件配置')}
      open={open}
      initialValues={initialValues}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 680,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit(values);
        return true;
      }}
    >
      <ProFormText
        name="eventKey"
        label={t('主键')}
        disabled={mode === 'edit'}
        rules={[
          { required: true, message: t('请输入主键') },
          { max: 50, message: t('主键不能超过50位') },
          {
            pattern: /^[A-Za-z0-9_]+$/,
            message: t('主键仅支持字母、数字和下划线'),
          },
        ]}
      />
      <ProFormText
        name="mainEventType"
        label={t('主事件编号')}
        rules={[
          { required: true, message: t('请输入主事件编号') },
          { max: 10, message: t('主事件编号不能超过10位') },
          { pattern: /^\d+$/, message: t('主事件编号必须为数字') },
        ]}
      />
      <ProFormText
        name="mainEventDec"
        label={t('主事件描述')}
        rules={[{ max: 50, message: t('主事件描述不能超过50位') }]}
      />
      <ProFormText
        name="subEventType"
        label={t('子事件编号')}
        rules={[
          { required: true, message: t('请输入子事件编号') },
          { max: 10, message: t('子事件编号不能超过10位') },
          { pattern: /^\d+$/, message: t('子事件编号必须为数字') },
        ]}
      />
      <ProFormText
        name="subEventDec"
        label={t('子事件描述')}
        rules={[{ max: 50, message: t('子事件描述不能超过50位') }]}
      />
      <ProFormText
        name="amountCode"
        label={t('Amount编号')}
        rules={[
          { required: true, message: t('请输入Amount编号') },
          { max: 10, message: t('Amount编号不能超过10位') },
          { pattern: /^\d+$/, message: t('Amount编号必须为数字') },
        ]}
      />
      <ProFormText
        name="amountDec"
        label={t('Amount编号描述')}
        rules={[{ max: 50, message: t('Amount编号描述不能超过50位') }]}
      />
    </ModalForm>
  );
};
