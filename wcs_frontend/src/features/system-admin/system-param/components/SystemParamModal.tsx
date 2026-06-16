import {
  ModalForm,
  ProFormSelect,
  ProFormText,
  ProFormTextArea,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  SystemParamCreatePayload,
  SystemParamOptions,
  SystemParamRecord,
  SystemParamUpdatePayload,
} from '../types';

type SystemParamModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  options: SystemParamOptions;
  initialValues?: Partial<SystemParamRecord>;
  onOpenChange: (open: boolean) => void;
  onSubmit: (
    values: SystemParamCreatePayload | SystemParamUpdatePayload,
  ) => Promise<void>;
};

export const SystemParamModal: React.FC<SystemParamModalProps> = ({
  mode,
  open,
  options,
  initialValues,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();
  const isEdit = mode === 'edit';

  return (
    <ModalForm<SystemParamCreatePayload>
      title={isEdit ? t('编辑系统参数') : t('新增系统参数')}
      open={open}
      initialValues={{
        isvalid: 'Y',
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
      <ProFormSelect
        name="orgId"
        label={t('公司')}
        options={options.orgForParam}
        disabled={isEdit}
        rules={[{ required: true, message: t('请选择公司') }]}
      />
      <ProFormSelect
        name="taskTypeId"
        label={t('任务类型')}
        options={options.taskTypeForParam}
        disabled={isEdit}
        rules={[{ required: true, message: t('请选择任务类型') }]}
      />
      <ProFormText
        name="paramName"
        label={t('参数名称')}
        disabled={isEdit}
        rules={[
          { required: true, message: t('请输入参数名称') },
          { max: 20, message: t('参数名称不能超过20位') },
        ]}
      />
      <ProFormTextArea
        name="paramValue"
        label={t('参数值')}
        fieldProps={{ rows: 4 }}
        rules={[
          { required: true, message: t('请输入参数值') },
          { max: 300, message: t('参数值不能超过300位') },
        ]}
      />
      <ProFormTextArea
        name="paramDesc"
        label={t('参数描述')}
        fieldProps={{ rows: 3 }}
        rules={[{ max: 200, message: t('参数描述不能超过200位') }]}
      />
      <ProFormTextArea
        name="paramDescEn"
        label={t('参数描述英文')}
        fieldProps={{ rows: 3 }}
        rules={[{ max: 200, message: t('参数描述英文不能超过200位') }]}
      />
      <ProFormSelect
        name="isvalid"
        label={t('有效标志')}
        options={options.yesOrNo}
        rules={[{ required: true, message: t('请选择有效标志') }]}
      />
    </ModalForm>
  );
};
