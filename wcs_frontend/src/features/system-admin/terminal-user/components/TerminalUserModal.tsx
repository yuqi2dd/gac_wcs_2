import {
  ModalForm,
  ProFormSelect,
  ProFormText,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  TerminalUserCreatePayload,
  TerminalUserOption,
  TerminalUserRecord,
  TerminalUserUpdatePayload,
} from '../types';

type TerminalUserModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<TerminalUserRecord>;
  validOptions: TerminalUserOption[];
  monitorOptions: TerminalUserOption[];
  leaderOptions: TerminalUserOption[];
  onOpenChange: (open: boolean) => void;
  onSubmit: (
    values: TerminalUserCreatePayload | TerminalUserUpdatePayload,
  ) => Promise<void>;
};

const toOptions = (items: TerminalUserOption[], t: (value: string) => string) =>
  items.map((item) => ({
    value: item.value,
    label: t(item.labelKey),
  }));

export const TerminalUserModal: React.FC<TerminalUserModalProps> = ({
  mode,
  open,
  initialValues,
  validOptions,
  monitorOptions,
  leaderOptions,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();
  const isEdit = mode === 'edit';

  return (
    <ModalForm<TerminalUserCreatePayload>
      title={isEdit ? t('编辑终端用户') : t('新增终端用户')}
      open={open}
      initialValues={{
        isValid: 'Y',
        isMonitor: 'N',
        isLeader: 'N',
        ...initialValues,
      }}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 760,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit(values);
        return true;
      }}
    >
      <ProFormText name="id" hidden />
      <ProFormText
        name="userId"
        label={t('用户ID')}
        rules={[
          { required: true, message: t('请输入用户ID') },
          { max: 64, message: t('用户ID不能超过64位') },
        ]}
      />
      <ProFormText
        name="terminalId"
        label={t('终端号')}
        rules={[
          { required: true, message: t('请输入终端号') },
          { max: 64, message: t('终端号不能超过64位') },
        ]}
      />
      <ProFormText
        name="positionId"
        label={t('岗位ID')}
        rules={[{ required: true, message: t('请输入岗位ID') }]}
      />
      <ProFormSelect
        name="isValid"
        label={t('有效状态')}
        options={toOptions(validOptions, t)}
        rules={[{ required: true, message: t('请选择有效状态') }]}
      />
      <ProFormSelect
        name="isMonitor"
        label={t('是否监控')}
        options={toOptions(monitorOptions, t)}
        rules={[{ required: true, message: t('请选择是否监控') }]}
      />
      <ProFormSelect
        name="isLeader"
        label={t('是否主管')}
        options={toOptions(leaderOptions, t)}
        rules={[{ required: true, message: t('请选择是否主管') }]}
      />
    </ModalForm>
  );
};
