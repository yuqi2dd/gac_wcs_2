import {
  ModalForm,
  ProFormSelect,
  ProFormText,
  ProFormTextArea,
} from '@ant-design/pro-components';
import type { FormInstance } from 'antd';
import React, { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import {
  OUTSOC_VALID_LABEL_KEYS,
  ROLE_LABEL_KEYS,
  toSelectOptions,
  VALID_LABEL_KEYS,
} from '@/features/tab-page/infoRepair/constants';
import type {
  AddressSavePayload,
  InfoRepairAddressRow,
  InfoRepairOutsocRow,
  InfoRepairPhoneRow,
  OutsocSavePayload,
  PhoneSavePayload,
  RecordKind,
} from '@/features/tab-page/infoRepair/types';

export type RecordFormModalProps = {
  open: boolean;
  kind: RecordKind;
  editingRecord?:
    | InfoRepairPhoneRow
    | InfoRepairAddressRow
    | InfoRepairOutsocRow;
  form: FormInstance<PhoneSavePayload | AddressSavePayload | OutsocSavePayload>;
  saving: boolean;
  onClose: () => void;
  onSubmit: () => void | Promise<void>;
};

/** 电话/地址/外包栏共用的新增与编辑弹窗 */
export const RecordFormModal: React.FC<RecordFormModalProps> = ({
  open,
  kind,
  editingRecord,
  form,
  saving,
  onClose,
  onSubmit,
}) => {
  const { t } = useTranslation();
  const roleOptions = useMemo(() => toSelectOptions(ROLE_LABEL_KEYS, t), [t]);
  const validOptions = useMemo(() => toSelectOptions(VALID_LABEL_KEYS, t), [t]);
  const outsocValidOptions = useMemo(
    () => toSelectOptions(OUTSOC_VALID_LABEL_KEYS, t),
    [t],
  );

  const title =
    kind === 'phone'
      ? editingRecord
        ? t('编辑电话栏信息')
        : t('添加电话栏信息')
      : kind === 'address'
        ? editingRecord
          ? t('编辑地址栏信息')
          : t('添加地址栏信息')
        : editingRecord
          ? t('编辑外包公司栏信息')
          : t('添加外包公司栏信息');

  return (
    <ModalForm<PhoneSavePayload | AddressSavePayload | OutsocSavePayload>
      form={form}
      open={open}
      title={title}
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
      <ProFormText name="contractNo" hidden />
      {kind === 'phone' || kind === 'address' ? (
        <>
          <ProFormSelect
            name="role"
            label={t('角色')}
            rules={[{ required: true }]}
            options={roleOptions}
          />
          <ProFormText
            name="businessName"
            label={t('名称')}
            rules={[{ required: true }]}
          />
          <ProFormText
            name={kind === 'phone' ? 'phoneType' : 'addressType'}
            label={kind === 'phone' ? t('电话类型') : t('地址类型')}
            rules={[{ required: true }]}
          />
          <ProFormText
            name={kind === 'phone' ? 'phoneNbr' : 'addressDetail'}
            label={kind === 'phone' ? t('电话号码') : t('联系地址')}
            rules={[{ required: true }]}
          />
          <ProFormText
            name="source"
            label={t('来源')}
            rules={[{ required: true }]}
          />
          <ProFormSelect
            name="isValid"
            label={t('是否有效')}
            rules={[{ required: true }]}
            options={validOptions}
          />
        </>
      ) : (
        <>
          <ProFormText
            name="outsocName"
            label={t('外包公司')}
            rules={[{ required: true }]}
          />
          <ProFormSelect
            name="isValid"
            label={t('是否有效')}
            rules={[{ required: true }]}
            options={outsocValidOptions}
          />
        </>
      )}
      <ProFormTextArea
        name="remark"
        label={t('备注')}
        fieldProps={{ rows: 3 }}
      />
    </ModalForm>
  );
};
