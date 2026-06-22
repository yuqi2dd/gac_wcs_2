import { type ProColumns, ProTable } from '@ant-design/pro-components';
import { Form, Input, Modal, Select } from 'antd';
import type { FormInstance } from 'antd';
import React, { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import {
  OUTSOC_VALID_LABELS,
  OUTSOC_VALID_OPTIONS,
  VALID_LABELS,
  VALID_OPTIONS,
} from '@/features/tab-page/infoRepair/constants';
import type {
  FeedbackTarget,
  InfoRepairFeedbackDetail,
} from '@/features/tab-page/infoRepair/types';

const formatLabel = (
  value?: string | null,
  labels?: Record<string, string>,
) => {
  if (!value) {
    return '-';
  }
  return labels?.[value] ?? value;
};

export type FeedbackModalProps = {
  open: boolean;
  target?: FeedbackTarget;
  detail?: InfoRepairFeedbackDetail;
  form: FormInstance<{ isValid: string; remark?: string }>;
  saving: boolean;
  compactTableLocale: { emptyText: string };
  onClose: () => void;
  onSubmit: () => void | Promise<void>;
};

/**
 * 电话/地址/外包记录的使用反馈弹窗，含历史反馈列表。
 */
export const FeedbackModal: React.FC<FeedbackModalProps> = ({
  open,
  target,
  detail,
  form,
  saving,
  compactTableLocale,
  onClose,
  onSubmit,
}) => {
  const { t } = useTranslation();

  const historyColumns = useMemo(
    () => [
      {
        title: t('是否有效'),
        dataIndex: 'isValid',
        render: (_: unknown, row: { isValid?: string | null }) =>
          formatLabel(
            row.isValid ?? undefined,
            target?.feedbackType === 'O' ? OUTSOC_VALID_LABELS : VALID_LABELS,
          ),
      },
      { title: t('备注'), dataIndex: 'remark' },
      { title: t('操作用户'), dataIndex: 'updateUser' },
      { title: t('操作时间'), dataIndex: 'updateTime' },
    ],
    [t, target?.feedbackType],
  );

  return (
    <Modal
      open={open}
      title={t('使用反馈')}
      width={900}
      onCancel={onClose}
      onOk={() => void onSubmit()}
      confirmLoading={saving}
      destroyOnClose
    >
      <Form form={form} layout="horizontal" labelCol={{ span: 4 }} wrapperCol={{ span: 24 }}>
        <Form.Item
          name="isValid"
          label={t('是否有效')}
          rules={[{ required: true }]}
        >
          <Select
            options={
              target?.feedbackType === 'O' ? OUTSOC_VALID_OPTIONS : VALID_OPTIONS
            }
          />
        </Form.Item>
        <Form.Item name="remark" label={t('备注')}>
          <Input.TextArea rows={3} />
        </Form.Item>
      </Form>
      <ProTable
        rowKey={(row, index) => `${row.updateTime}-${index}`}
        search={false}
        options={false}
        pagination={false}
        size="small"
        locale={compactTableLocale}
        style={{ marginTop: 16 }}
        columns={historyColumns as ProColumns[]}
        dataSource={detail?.history ?? []}
      />
    </Modal>
  );
};
