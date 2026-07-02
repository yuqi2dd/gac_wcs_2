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
  EstimateRow,
  RepossHandleInfoOptions,
  SaveEstimateRequest,
} from '@/features/tab-page/repossHandleInfo/types';

export type EstimateFormModalProps = {
  open: boolean;
  editingRecord?: EstimateRow;
  form: FormInstance<SaveEstimateRequest>;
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

/** 第三方评估新增与编辑弹窗 */
export const EstimateFormModal: React.FC<EstimateFormModalProps> = ({
  open,
  editingRecord,
  form,
  saving,
  options,
  onClose,
  onSubmit,
}) => {
  const { t } = useTranslation();

  const assessCompanyOptions = useMemo(
    () => optionItems(options.assessCompanyOptions),
    [options.assessCompanyOptions],
  );
  const booleanOptions = useMemo(
    () => optionItems(options.booleanOptions),
    [options.booleanOptions],
  );
  const assessModeOptions = useMemo(
    () => optionItems(options.assessModeOptions),
    [options.assessModeOptions],
  );

  return (
    <ModalForm<SaveEstimateRequest>
      form={form}
      open={open}
      title={editingRecord ? t('编辑评估') : t('新增评估')}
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
      <ProFormSelect
        name="assessCompany"
        label={t('评估公司')}
        rules={[{ required: true, message: t('请选择评估公司') }]}
        showSearch
        options={assessCompanyOptions}
      />
      <ProFormText name="assessPrice" label={t('评估价格')} />
      <ProFormDatePicker
        name="estimateDate"
        label={t('评估日期')}
      />
      <ProFormSelect
        name="assessRecord"
        label={t('有无评估报告')}
        options={booleanOptions}
        fieldProps={{ allowClear: true }}
      />
      <ProFormSelect
        name="assessMode"
        label={t('评估方式')}
        options={assessModeOptions}
        fieldProps={{ allowClear: true }}
      />
    </ModalForm>
  );
};
