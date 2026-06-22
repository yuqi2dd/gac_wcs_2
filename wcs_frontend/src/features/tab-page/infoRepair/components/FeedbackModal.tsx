import { type ProColumns, ProTable } from '@ant-design/pro-components';
import type { FormInstance } from 'antd';
import { Form, Input, Modal, Select, Spin } from 'antd';
import React, { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import type {
  FeedbackTarget,
  InfoRepairFeedbackDetail,
} from '@/features/tab-page/infoRepair/types';
import { useInfoRepairLabels } from '@/features/tab-page/infoRepair/useInfoRepairLabels';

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
  loading: boolean;
  saving: boolean;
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
  loading,
  saving,
  onClose,
  onSubmit,
}) => {
  const { t } = useTranslation();
  const labels = useInfoRepairLabels();

  const historyColumns = useMemo(
    () => [
      {
        title: t('是否有效'),
        dataIndex: 'isValid',
        render: (_: unknown, row: { isValid?: string | null }) =>
          formatLabel(
            row.isValid ?? undefined,
            target?.feedbackType === 'O'
              ? labels.outsocValidLabels
              : labels.validLabels,
          ),
      },
      { title: t('备注'), dataIndex: 'remark' },
      { title: t('操作用户'), dataIndex: 'updateUser' },
      { title: t('操作时间'), dataIndex: 'updateTime' },
    ],
    [t, target?.feedbackType, labels.outsocValidLabels, labels.validLabels],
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
      <Spin spinning={loading}>
        <Form
          form={form}
          layout="horizontal"
          labelCol={{ span: 4 }}
          wrapperCol={{ span: 24 }}
        >
          <Form.Item
            name="isValid"
            label={t('是否有效')}
            rules={[{ required: true }]}
          >
            <Select
              options={
                target?.feedbackType === 'O'
                  ? labels.outsocValidOptions
                  : labels.validOptions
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
          locale={{ emptyText: t('暂无数据') }}
          style={{ marginTop: 16 }}
          columns={historyColumns as ProColumns[]}
          dataSource={detail?.history ?? []}
        />
      </Spin>
    </Modal>
  );
};
