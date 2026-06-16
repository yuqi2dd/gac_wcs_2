import {
  ModalForm,
  ProFormText,
  ProFormTextArea,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  RoleCreatePayload,
  RoleRecord,
  RoleUpdatePayload,
} from '../types';

type RoleModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<RoleRecord>;
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: RoleCreatePayload | RoleUpdatePayload) => Promise<void>;
};

export const RoleModal: React.FC<RoleModalProps> = ({
  mode,
  open,
  initialValues,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<RoleCreatePayload>
      title={mode === 'create' ? t('新增角色') : t('编辑角色')}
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
        name="roleId"
        label={t('角色ID')}
        disabled={mode === 'edit'}
        rules={[
          { required: true, message: t('请输入角色ID') },
          { max: 20, message: t('角色ID不能超过20位') },
        ]}
      />
      <ProFormText name="roleName" label={t('角色名称')} />
      <ProFormText name="roleNameEn" label={t('角色英文名')} />
      <ProFormTextArea name="roleDesc" label={t('角色描述')} fieldProps={{ rows: 3 }} />
      <ProFormTextArea
        name="roleDescEn"
        label={t('角色英文描述')}
        fieldProps={{ rows: 3 }}
      />
    </ModalForm>
  );
};
