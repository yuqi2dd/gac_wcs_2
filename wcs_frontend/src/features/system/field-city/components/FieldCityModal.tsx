import {
  ModalForm,
  ProFormDigit,
  ProFormSelect,
  ProFormText,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  FieldCityCity,
  FieldCityCreatePayload,
  FieldCityDetail,
  FieldCityPositionOption,
  FieldCityState,
  FieldCityUpdatePayload,
} from '../types';

type FieldCityModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  title: string;
  initialValues?: Partial<FieldCityDetail & FieldCityCreatePayload>;
  stateOptions: FieldCityState[];
  cityOptions: FieldCityCity[];
  positionOptions: FieldCityPositionOption[];
  onOpenChange: (open: boolean) => void;
  onStateChange: (stateCode?: string) => void;
  onCityChange: (cityCode?: string) => void;
  onSubmit: (
    values: FieldCityCreatePayload | FieldCityUpdatePayload,
  ) => Promise<void>;
};

export const FieldCityModal: React.FC<FieldCityModalProps> = ({
  mode,
  open,
  title,
  initialValues,
  stateOptions,
  cityOptions,
  positionOptions,
  onOpenChange,
  onStateChange,
  onCityChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<FieldCityCreatePayload>
      title={t(title)}
      open={open}
      initialValues={initialValues}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 620,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit(values);
        return true;
      }}
    >
      {mode === 'create' ? (
        <>
          <ProFormSelect
            name="stateCode"
            label={t('省份')}
            options={stateOptions.map((item) => ({
              label: item.stateName,
              value: item.stateCode,
            }))}
            rules={[{ required: true, message: t('请选择省份') }]}
            fieldProps={{
              onChange: (value) => onStateChange(value as string | undefined),
            }}
          />
          <ProFormSelect
            name="cityCode"
            label={t('城市')}
            options={cityOptions.map((item) => ({
              label: item.cityName,
              value: item.cityCode,
            }))}
            rules={[{ required: true, message: t('请选择城市') }]}
            fieldProps={{
              onChange: (value) => onCityChange(value as string | undefined),
            }}
          />
          <ProFormSelect
            name="positionId"
            label={t('岗位')}
            options={positionOptions.map((item) => ({
              label: `${item.positionId}${item.positionName ? ` / ${item.positionName}` : ''}`,
              value: item.positionId,
            }))}
            rules={[{ required: true, message: t('请选择岗位') }]}
          />
        </>
      ) : (
        <>
          <ProFormText name="cityCode" label={t('城市编码')} disabled />
          <ProFormText name="cityName" label={t('城市')} disabled />
          <ProFormText name="positionId" label={t('岗位ID')} disabled />
          <ProFormText name="positionName" label={t('岗位名称')} disabled />
        </>
      )}
      <ProFormDigit
        name="power"
        label={t('权重')}
        min={0}
        max={999}
        fieldProps={{ precision: 0 }}
        rules={[{ required: true, message: t('请输入权重') }]}
      />
    </ModalForm>
  );
};
