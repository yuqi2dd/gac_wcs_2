import { LockOutlined } from '@ant-design/icons';
import { ModalForm, ProFormText } from '@ant-design/pro-components';
import { App } from 'antd';
import React from 'react';
import { useTranslation } from 'react-i18next';
import { changePassword, clearSession } from '@/services/auth';

type ChangePasswordModalProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onSuccess: () => Promise<void> | void;
};

type FormValues = {
  oldPassword: string;
  newPassword: string;
  confirmPassword: string;
};

export const ChangePasswordModal: React.FC<ChangePasswordModalProps> = ({
  open,
  onOpenChange,
  onSuccess,
}) => {
  const { t } = useTranslation();
  const { message } = App.useApp();

  return (
    <ModalForm<FormValues>
      title={t('修改密码')}
      open={open}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await changePassword({
          oldPassword: values.oldPassword,
          newPassword: values.newPassword,
        });
        message.success(t('修改密码成功，请重新登录'));
        clearSession();
        await onSuccess();
        return true;
      }}
    >
      <ProFormText.Password
        name="oldPassword"
        label={t('原密码')}
        fieldProps={{ prefix: <LockOutlined /> }}
        rules={[{ required: true, message: t('请输入原密码') }]}
      />
      <ProFormText.Password
        name="newPassword"
        label={t('新密码')}
        fieldProps={{ prefix: <LockOutlined /> }}
        rules={[
          { required: true, message: t('请输入新密码') },
          ({ getFieldValue }) => ({
            validator(_, value) {
              if (!value || value !== getFieldValue('oldPassword')) {
                return Promise.resolve();
              }

              return Promise.reject(new Error(t('新密码不能与原密码相同')));
            },
          }),
        ]}
      />
      <ProFormText.Password
        name="confirmPassword"
        label={t('确认新密码')}
        fieldProps={{ prefix: <LockOutlined /> }}
        rules={[
          { required: true, message: t('请再次输入新密码') },
          ({ getFieldValue }) => ({
            validator(_, value) {
              if (!value || value === getFieldValue('newPassword')) {
                return Promise.resolve();
              }

              return Promise.reject(new Error(t('两次输入的新密码不一致')));
            },
          }),
        ]}
      />
    </ModalForm>
  );
};
