import type { FormInstance } from 'antd';
import { Form, Input, Modal, Select } from 'antd';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type {
  AddressSavePayload,
  InfoRepairAddressRow,
  InfoRepairOutsocRow,
  InfoRepairPhoneRow,
  OutsocSavePayload,
  PhoneSavePayload,
  RecordKind,
} from '@/features/tab-page/infoRepair/types';
import { useInfoRepairLabels } from '@/features/tab-page/infoRepair/useInfoRepairLabels';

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

/**
 * 电话/地址/外包栏共用的新增与编辑弹窗。
 */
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
  const labels = useInfoRepairLabels();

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
    <Modal
      open={open}
      title={title}
      onCancel={onClose}
      onOk={() => void onSubmit()}
      confirmLoading={saving}
      destroyOnClose
    >
      <Form
        form={form}
        layout="horizontal"
        labelCol={{ span: 4 }}
        wrapperCol={{ span: 24 }}
      >
        <Form.Item name="caseId" hidden>
          <Input />
        </Form.Item>
        <Form.Item name="contractNo" hidden>
          <Input />
        </Form.Item>
        {kind === 'phone' || kind === 'address' ? (
          <>
            <Form.Item
              name="role"
              label={t('角色')}
              rules={[{ required: true }]}
            >
              <Select options={labels.roleOptions} />
            </Form.Item>
            <Form.Item
              name="businessName"
              label={t('名称')}
              rules={[{ required: true }]}
            >
              <Input />
            </Form.Item>
            <Form.Item
              name={kind === 'phone' ? 'phoneType' : 'addressType'}
              label={kind === 'phone' ? t('电话类型') : t('地址类型')}
              rules={[{ required: true }]}
            >
              <Input />
            </Form.Item>
            <Form.Item
              name={kind === 'phone' ? 'phoneNbr' : 'addressDetail'}
              label={kind === 'phone' ? t('电话号码') : t('联系地址')}
              rules={[{ required: true }]}
            >
              <Input />
            </Form.Item>
            <Form.Item
              name="source"
              label={t('来源')}
              rules={[{ required: true }]}
            >
              <Input />
            </Form.Item>
            <Form.Item
              name="isValid"
              label={t('是否有效')}
              rules={[{ required: true }]}
            >
              <Select options={labels.validOptions} />
            </Form.Item>
          </>
        ) : (
          <>
            <Form.Item
              name="outsocName"
              label={t('外包公司')}
              rules={[{ required: true }]}
            >
              <Input />
            </Form.Item>
            <Form.Item
              name="isValid"
              label={t('是否有效')}
              rules={[{ required: true }]}
            >
              <Select options={labels.outsocValidOptions} />
            </Form.Item>
          </>
        )}
        <Form.Item name="remark" label={t('备注')}>
          <Input.TextArea rows={3} />
        </Form.Item>
      </Form>
    </Modal>
  );
};
