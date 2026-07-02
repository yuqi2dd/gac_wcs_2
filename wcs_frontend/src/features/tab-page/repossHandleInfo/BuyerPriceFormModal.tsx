import {
  ModalForm, ProFormDatePicker,
  ProFormSelect,
  ProFormText,
} from '@ant-design/pro-components';
import type { FormInstance } from 'antd';
import React, { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import type {
  RepossHandleInfoOption,
  BuyerPriceRow,
  RepossHandleInfoOptions,
  SaveBuyerPriceRequest,
} from '@/features/tab-page/repossHandleInfo/types';

export type BuyerPriceFormModalProps = {
  open: boolean;
  editingRecord?: BuyerPriceRow;
  form: FormInstance<SaveBuyerPriceRequest>;
  saving: boolean;
  options: RepossHandleInfoOptions;
  onClose: () => void;
  onSubmit: () => void | Promise<void>;
};

const optionItems = (options?: RepossHandleInfoOption[]) =>
  (options ?? []).map((option) => ({
    value: option.value,
    label: option.label,
  }));

/** 买家报价新增与编辑弹窗 */
export const BuyerPriceFormModal: React.FC<BuyerPriceFormModalProps> = ({
  open,
  editingRecord,
  form,
  saving,
  options,
  onClose,
  onSubmit,
}) => {
  const { t } = useTranslation();

  const buyerPriceModeOptions = useMemo(
    () => optionItems(options.buyerPriceModeOptions),
    [options.buyerPriceModeOptions],
  );

  return (
    <ModalForm<SaveBuyerPriceRequest>
      form={form}
      open={open}
      title={editingRecord ? t('编辑报价') : t('新增报价')}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
      }}
      submitter={{
        submitButtonProps: {
          loading: saving,
        },
      }}
      onOpenChange={(nextOpen) => {
        if (!nextOpen) {
          onClose();
        }
      }}
      onFinish={async () => {
        await onSubmit();
        return true;
      }}
    >
      <ProFormText
        name="buyerName"
        label={t('报价人')}
        rules={[{ required: true, message: t('请输入报价人') }]}
      />
      <ProFormText name="buyerPrice" label={t('报价')} />
      <ProFormText name="buyerPhone" label={t('联系电话')} />
      <ProFormDatePicker
        name="buyerPriceDate"
        label={t('报价日期')}
      />
      <ProFormSelect
        name="buyerPriceMode"
        label={t('报价模式')}
        options={buyerPriceModeOptions}
        fieldProps={{ allowClear: true }}
      />
    </ModalForm>
  );
};
