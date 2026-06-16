import {
  ModalForm,
  ProFormDigit,
  ProFormRadio,
  ProFormText,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  ModelTypeCreatePayload,
  ModelTypeRecord,
  ModelTypeUpdatePayload,
} from '../types';

type ModelTypeModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<ModelTypeRecord>;
  onOpenChange: (open: boolean) => void;
  onSubmit: (
    values: ModelTypeCreatePayload | ModelTypeUpdatePayload,
  ) => Promise<void>;
};

export const ModelTypeModal: React.FC<ModelTypeModalProps> = ({
  mode,
  open,
  initialValues,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<ModelTypeCreatePayload>
      title={mode === 'create' ? t('新增模块类型') : t('编辑模块类型')}
      open={open}
      initialValues={{
        isvalid: 'Y',
        ...initialValues,
      }}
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
        name="modelTypeId"
        label={t('模块类型ID')}
        disabled={mode === 'edit'}
        rules={[
          { required: true, message: t('请输入模块类型ID') },
          { max: 8, message: t('模块类型ID不能超过8位') },
        ]}
      />
      <ProFormText
        name="modeltypeName"
        label={t('模块类型名称')}
        rules={[
          { required: true, message: t('请输入模块类型名称') },
          { max: 60, message: t('模块类型名称不能超过60位') },
        ]}
      />
      <ProFormText
        name="modeltypeNameEn"
        label={t('模块类型英文名')}
        rules={[{ max: 60, message: t('模块类型英文名不能超过60位') }]}
      />
      <ProFormRadio.Group
        name="isvalid"
        label={t('有效标志')}
        options={[
          { label: t('有效'), value: 'Y' },
          { label: t('无效'), value: 'N' },
        ]}
        rules={[{ required: true, message: t('请选择有效标志') }]}
      />
      <ProFormText
        name="icon"
        label={t('图标')}
        rules={[{ max: 100, message: t('图标不能超过100位') }]}
      />
      <ProFormDigit name="sort" label={t('显示顺序')} min={0} />
    </ModalForm>
  );
};
