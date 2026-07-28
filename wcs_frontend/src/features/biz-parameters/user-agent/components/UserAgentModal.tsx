/**
 * 催收员坐席映射新增/编辑弹窗。
 * 新增时 userId 来自未映射用户下拉；编辑时 userId 只读。
 */
import {
  ModalForm,
  ProFormSelect,
  ProFormText,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  UserAgentDto,
  UserAgentOption,
  UserAgentSaveRequest,
} from '../types';

type UserAgentModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<UserAgentDto>;
  users: UserAgentOption[];
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: UserAgentSaveRequest) => Promise<void>;
};

const toSelectOptions = (items: UserAgentOption[]) =>
  items.map((item) => ({
    value: item.value,
    label: item.labelI18N || item.labelCn || item.labelEn || item.value,
  }));

export const UserAgentModal: React.FC<UserAgentModalProps> = ({
  mode,
  open,
  initialValues,
  users,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<UserAgentSaveRequest>
      title={
        mode === 'create' ? t('新增催收员坐席映射') : t('编辑催收员坐席映射')
      }
      open={open}
      initialValues={initialValues}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 560,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit({
          ...values,
          seq: initialValues?.seq,
          userId:
            mode === 'edit'
              ? (initialValues?.userId ?? values.userId)
              : values.userId,
        });
        return true;
      }}
    >
      {mode === 'create' ? (
        <ProFormSelect
          name="userId"
          label={t('用户ID')}
          options={toSelectOptions(users)}
          showSearch
          rules={[{ required: true, message: t('请选择催收员') }]}
        />
      ) : (
        <ProFormText name="userId" label={t('用户ID')} disabled />
      )}
      <ProFormText
        name="agentId"
        label={t('AD域用户名')}
        rules={[
          { required: true, message: t('请输入AD域用户名') },
          { max: 35, message: t('AD域用户名不能超过35位') },
        ]}
      />
      <ProFormText
        name="phoneNum"
        label={t('话机号码')}
        rules={[
          { required: true, message: t('请输入话机号码') },
          { max: 15, message: t('话机号码不能超过15位') },
        ]}
      />
    </ModalForm>
  );
};
