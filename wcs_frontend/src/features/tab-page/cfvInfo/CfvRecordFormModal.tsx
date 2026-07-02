import {
  ModalForm,
  ProFormDatePicker,
  ProFormDateTimePicker,
  ProFormDigit,
  ProFormSelect,
  ProFormText,
  ProFormTextArea,
} from '@ant-design/pro-components';
import type { FormInstance } from 'antd';
import React, { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import type {
  CfvInfoOptionItem,
  CfvInfoRecordRow,
  CfvInfoRecordSavePayload,
} from '@/features/tab-page/cfvInfo/types';

const toSelectOptions = (items: CfvInfoOptionItem[]) =>
  items.map((item) => ({ value: item.value, label: item.label }));

export type CfvRecordFormModalProps = {
  open: boolean;
  editingRecord?: CfvInfoRecordRow;
  form: FormInstance<CfvInfoRecordSavePayload>;
  saving: boolean;
  getOptions: (key: string) => CfvInfoOptionItem[];
  onClose: () => void;
  onSubmit: () => void | Promise<void>;
};

/** 家访记录新增与编辑弹窗 */
export const CfvRecordFormModal: React.FC<CfvRecordFormModalProps> = ({
  open,
  editingRecord,
  form,
  saving,
  getOptions,
  onClose,
  onSubmit,
}) => {
  const { t } = useTranslation();

  const contactedOptions = useMemo(
    () => toSelectOptions(getOptions('commonMap0')),
    [getOptions],
  );
  const visitTypeOptions = useMemo(
    () => toSelectOptions(getOptions('visitAddrTypeMap')),
    [getOptions],
  );
  const nextActionOptions = useMemo(
    () => toSelectOptions(getOptions('cfvNextActionMap')),
    [getOptions],
  );

  return (
    <ModalForm<CfvInfoRecordSavePayload>
      form={form}
      open={open}
      title={editingRecord ? t('编辑家访记录') : t('新增家访记录')}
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
      <ProFormText name="caseId" hidden />
      <ProFormSelect
        name="contactedBfVisit"
        label={t('家访前已联系')}
        rules={[{ required: true }]}
        options={contactedOptions}
      />
      <ProFormDateTimePicker
        name="visitDate"
        label={t('家访时间')}
        rules={[{ required: true }]}
        fieldProps={ {format: 'YYYY-MM-DD HH:mm'}}
      />
      <ProFormSelect
        name="visitType"
        label={t('家访地址类型')}
        rules={[{ required: true }]}
        options={visitTypeOptions}
      />
      <ProFormDigit
        name="odAmountWhenVisit"
        label={t('家访日逾期金额')}
        fieldProps={{ style: { width: '100%' } }}
      />
      <ProFormSelect
        name="nextAction"
        label={t('下一步行动建议')}
        rules={[{ required: true }]}
        options={nextActionOptions}
      />
      <ProFormTextArea
        name="detailOfNextAction"
        label={t('详细行动方案')}
        fieldProps={{ rows: 4 }}
      />
      <ProFormDatePicker
        name="nextReviewDate"
        label={t('行动效果检验日期')}
        rules={[{ required: true }]}
      />
    </ModalForm>
  );
};
