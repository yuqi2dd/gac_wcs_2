import {
  ModalForm,
  ProFormRadio,
  ProFormText,
  ProFormTextArea,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type { PositionDetail, PositionFormValues } from '../types';

type PositionModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<PositionDetail>;
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: PositionFormValues) => Promise<void>;
};

export const PositionModal: React.FC<PositionModalProps> = ({
  mode,
  open,
  initialValues,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<PositionFormValues>
      title={mode === 'create' ? t('新增岗位') : t('编辑岗位')}
      open={open}
      initialValues={{
        isOutsource: 'N',
        ...initialValues,
      }}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 640,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit(values);
        return true;
      }}
    >
      <ProFormText
        name="positionId"
        label={t('岗位ID')}
        disabled={mode === 'edit'}
        rules={[
          { required: true, message: t('请输入岗位ID') },
          { max: 10, message: t('岗位ID不能超过10位') },
        ]}
      />
      <ProFormText
        name="parentPositionId"
        label={t('上级岗位ID')}
        rules={[{ required: true, message: t('请输入上级岗位ID') }]}
      />
      <ProFormText
        name="positionName"
        label={t('岗位名称')}
        rules={[{ required: true, message: t('请输入岗位名称') }]}
      />
      <ProFormText name="positionNameEn" label={t('岗位英文名')} />
      <ProFormTextArea
        name="positionDesc"
        label={t('岗位描述')}
        fieldProps={{ rows: 3 }}
      />
      <ProFormRadio.Group
        name="isOutsource"
        label={t('外包岗位')}
        options={[
          { label: t('否'), value: 'N' },
          { label: t('是'), value: 'Y' },
        ]}
      />
    </ModalForm>
  );
};
