import {
  ModalForm,
  ProFormDatePicker,
  ProFormDigit,
  ProFormRadio,
  ProFormText,
  ProFormTextArea,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  LegacyUser,
  UserCreatePayload,
  UserUpdatePayload,
} from '../types';

type UserModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<LegacyUser>;
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: UserCreatePayload | UserUpdatePayload) => Promise<void>;
};

export const UserModal: React.FC<UserModalProps> = ({
  mode,
  open,
  initialValues,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<UserCreatePayload>
      title={mode === 'create' ? t('新增用户') : t('编辑用户')}
      open={open}
      initialValues={{
        haltCode: 'N',
        ...initialValues,
      }}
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
      <ProFormText
        name="userId"
        label={t('用户ID')}
        disabled={mode === 'edit'}
        rules={[
          { required: true, message: t('请输入用户ID') },
          { max: 32, message: t('用户ID不能超过32位') },
        ]}
      />
      {mode === 'create' ? (
        <ProFormText.Password
          name="password"
          label={t('初始密码')}
          rules={[
            { required: true, message: t('请输入初始密码') },
            { min: 8, message: t('初始密码至少8位字母数字') },
          ]}
        />
      ) : null}
      <ProFormText name="employeeNum" label={t('工号')} />
      <ProFormText name="employeeIdNum" label={t('证件号')} />
      <ProFormText name="userNameCn" label={t('中文名')} />
      <ProFormText name="userNameEn" label={t('英文名')} />
      <ProFormText name="phoneNum" label={t('手机号')} />
      <ProFormText name="phoneExtNum" label={t('分机号')} />
      <ProFormDatePicker name="joinDate" label={t('入职日期')} />
      <ProFormDatePicker name="dimissionDate" label={t('离职日期')} />
      <ProFormDigit name="loginS" label={t('允许登录开始小时')} min={0} max={24} />
      <ProFormDigit name="loginE" label={t('允许登录结束小时')} min={0} max={24} />
      <ProFormRadio.Group
        name="haltCode"
        label={t('停用状态')}
        options={[
          { label: t('启用'), value: 'N' },
          { label: t('停用'), value: 'Y' },
        ]}
      />
      <ProFormText name="haltReason" label={t('停用原因')} />
      <ProFormTextArea name="memo" label={t('备注')} fieldProps={{ rows: 3 }} />
    </ModalForm>
  );
};
