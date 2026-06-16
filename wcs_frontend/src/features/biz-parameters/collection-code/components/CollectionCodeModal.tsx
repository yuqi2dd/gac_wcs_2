import {
  ModalForm,
  ProFormCheckbox,
  ProFormDigit,
  ProFormRadio,
  ProFormText,
  ProFormTextArea,
} from '@ant-design/pro-components';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  CollectionCodeDto,
  CollectionCodeFormValues,
  CollectionCodeSaveRequest,
} from '../types';

const YES_NO_OPTIONS = [
  { label: '是', value: 'Y' },
  { label: '否', value: 'N' },
];

export const COLLECTION_CASE_TYPE_OPTIONS: { label: string; value: string }[] = [
  { label: '电话催收', value: 'blPhoneColl' },
  { label: '实地催收', value: 'blFieldColl' },
  { label: '外包', value: 'blOutsrColl' },
  { label: '诉讼', value: 'blLitigColl' },
  { label: '车辆处置', value: 'blRepossCol' },
  { label: '信息修复', value: 'blInfRepair' },
  { label: '其他', value: 'blOtherBowl' },
  { label: '待核销', value: 'blPreWrtoff' },
];

const CASE_TYPE_KEYS = COLLECTION_CASE_TYPE_OPTIONS.map((item) => item.value);

export const toCollectionCodeFormValues = (
  record?: Partial<CollectionCodeDto>,
): Partial<CollectionCodeFormValues> | undefined => {
  if (!record) {
    return undefined;
  }

  return {
    ...record,
    caseTypeFlags: CASE_TYPE_KEYS.filter(
      (key) => record[key as keyof CollectionCodeDto] === 'Y',
    ),
  };
};

export const toCollectionCodePayload = (
  values: CollectionCodeFormValues,
): CollectionCodeSaveRequest => {
  const selected = new Set(values.caseTypeFlags ?? []);

  return {
    collectionCodeId: values.collectionCodeId.trim(),
    collectionCodeName: values.collectionCodeName.trim(),
    collectionCodeComment: values.collectionCodeComment.trim(),
    isEffectable: values.isEffectable,
    isPtpAmount: values.isPtpAmount,
    appointmentDay: values.appointmentDay,
    blPhoneColl: selected.has('blPhoneColl') ? 'Y' : 'N',
    blFieldColl: selected.has('blFieldColl') ? 'Y' : 'N',
    blOutsrColl: selected.has('blOutsrColl') ? 'Y' : 'N',
    blLitigColl: selected.has('blLitigColl') ? 'Y' : 'N',
    blPreWrtoff: selected.has('blPreWrtoff') ? 'Y' : 'N',
    blOtherBowl: selected.has('blOtherBowl') ? 'Y' : 'N',
    blRepossCol: selected.has('blRepossCol') ? 'Y' : 'N',
    blInfRepair: selected.has('blInfRepair') ? 'Y' : 'N',
  };
};

type CollectionCodeModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<CollectionCodeDto>;
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: CollectionCodeSaveRequest) => Promise<void>;
};

export const CollectionCodeModal: React.FC<CollectionCodeModalProps> = ({
  mode,
  open,
  initialValues,
  onOpenChange,
  onSubmit,
}) => {
  const { t } = useTranslation();

  return (
    <ModalForm<CollectionCodeFormValues>
      title={mode === 'create' ? t('新增催收代码') : t('编辑催收代码')}
      open={open}
      initialValues={{
        isEffectable: 'Y',
        isPtpAmount: 'N',
        appointmentDay: 0,
        ...toCollectionCodeFormValues(initialValues),
      }}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 760,
      }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        await onSubmit(toCollectionCodePayload(values));
        return true;
      }}
    >
      <ProFormText
        name="collectionCodeId"
        label={t('催收代码')}
        disabled={mode === 'edit'}
        rules={[
          { required: true, message: t('请输入催收代码') },
          { len: 8, message: t('催收代码必须为8位') },
          {
            pattern: /^[A-Za-z0-9]{8}$/,
            message: t('催收代码必须为8位字母或数字'),
          },
        ]}
      />
      <ProFormText
        name="collectionCodeName"
        label={t('催收代码名称')}
        rules={[
          { required: true, message: t('请输入催收代码名称') },
          { max: 15, message: t('催收代码名称不能超过15位') },
        ]}
      />
      <ProFormTextArea
        name="collectionCodeComment"
        label={t('催收代码备注')}
        fieldProps={{ rows: 3 }}
        rules={[
          { required: true, message: t('请输入催收代码备注') },
          { max: 60, message: t('催收代码备注不能超过60位') },
        ]}
      />
      <ProFormRadio.Group
        name="isEffectable"
        label={t('是否有效')}
        options={YES_NO_OPTIONS.map((item) => ({
          ...item,
          label: t(item.label),
        }))}
      />
      <ProFormRadio.Group
        name="isPtpAmount"
        label={t('是否具有承诺金额属性')}
        options={YES_NO_OPTIONS.map((item) => ({
          ...item,
          label: t(item.label),
        }))}
      />
      <ProFormDigit
        name="appointmentDay"
        label={t('约会天数')}
        min={0}
        fieldProps={{ precision: 0 }}
        rules={[
          { required: true, message: t('请输入约会天数') },
          { type: 'number', min: 0, message: t('约会天数不能小于0') },
        ]}
      />
      <ProFormCheckbox.Group
        name="caseTypeFlags"
        label={t('所属案件类型')}
        options={COLLECTION_CASE_TYPE_OPTIONS.map((item) => ({
          ...item,
          label: t(item.label),
        }))}
      />
    </ModalForm>
  );
};
