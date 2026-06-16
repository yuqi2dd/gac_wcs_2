import {
  ModalForm,
  ProFormSelect,
  ProFormText,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  ModelCreatePayload,
  ModelRecord,
  ModelTypeOption,
  ModelUpdatePayload,
} from '../types';

type ModelModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<ModelRecord>;
  modelTypeOptions: ModelTypeOption[];
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: ModelCreatePayload | ModelUpdatePayload) => Promise<void>;
};

export const ModelModal: React.FC<ModelModalProps> = ({
  mode,
  open,
  initialValues,
  modelTypeOptions,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<ModelCreatePayload>
      title={mode === 'create' ? t('新增模块') : t('编辑模块')}
      open={open}
      initialValues={initialValues}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit(values);
        return true;
      }}
    >
      <ProFormText
        name="modelId"
        label={t('模块ID')}
        disabled={mode === 'edit'}
        rules={[
          { required: true, message: t('请输入模块ID') },
          { max: 10, message: t('模块ID不能超过10位') },
        ]}
      />
      <ProFormSelect
        name="modelTypeId"
        label={t('模块类型ID')}
        options={modelTypeOptions}
        rules={[{ required: true, message: t('请选择模块类型') }]}
      />
      <ProFormText
        name="modelName"
        label={t('模块名称')}
        rules={[
          { required: true, message: t('请输入模块名称') },
          { max: 40, message: t('模块名称不能超过40位') },
        ]}
      />
      <ProFormText
        name="modelNameEng"
        label={t('模块英文名')}
        rules={[{ max: 40, message: t('模块英文名不能超过40位') }]}
      />
      <ProFormText
        name="modelUrl"
        label={t('模块URL')}
        rules={[{ max: 120, message: t('模块URL不能超过120位') }]}
      />
      <ProFormText
        name="modelKey"
        label={t('模块KEY')}
        disabled={mode === 'edit'}
        rules={[{ max: 60, message: t('模块KEY不能超过60位') }]}
      />
      <ProFormText
        name="icon"
        label={t('图标')}
        rules={[{ max: 64, message: t('图标不能超过64位') }]}
      />
    </ModalForm>
  );
};
