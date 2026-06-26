import {
  ModalForm,
  type ProColumns,
  ProFormSelect,
  ProFormTextArea,
  ProTable,
} from '@ant-design/pro-components';
import type { FormInstance } from 'antd';
import { Spin } from 'antd';
import React, { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import {
  OUTSOC_VALID_LABEL_KEYS,
  toLabelMap,
  toSelectOptions,
  VALID_LABEL_KEYS,
} from '@/features/tab-page/infoRepair/constants';
import type {
  FeedbackTarget,
  InfoRepairFeedbackDetail,
} from '@/features/tab-page/infoRepair/types';
import { displayCodeLabel } from '@/utils';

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

/** 电话/地址/外包记录的使用反馈弹窗，含历史反馈列表 */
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
  const validLabels = useMemo(() => toLabelMap(VALID_LABEL_KEYS, t), [t]);
  const outsocValidLabels = useMemo(
    () => toLabelMap(OUTSOC_VALID_LABEL_KEYS, t),
    [t],
  );
  const validOptions = useMemo(() => toSelectOptions(VALID_LABEL_KEYS, t), [t]);
  const outsocValidOptions = useMemo(
    () => toSelectOptions(OUTSOC_VALID_LABEL_KEYS, t),
    [t],
  );

  const historyColumns = useMemo(
    () => [
      {
        title: t('是否有效'),
        dataIndex: 'isValid',
        render: (_: unknown, row: { isValid?: string | null }) =>
          displayCodeLabel(
            row.isValid ?? undefined,
            target?.feedbackType === 'O' ? outsocValidLabels : validLabels,
          ),
      },
      { title: t('备注'), dataIndex: 'remark' },
      { title: t('操作用户'), dataIndex: 'updateUser' },
      { title: t('操作时间'), dataIndex: 'updateTime' },
    ],
    [t, target?.feedbackType, outsocValidLabels, validLabels],
  );

  return (
    <ModalForm<{ isValid: string; remark?: string }>
      form={form}
      open={open}
      title={t('使用反馈')}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 900,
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
      <Spin spinning={loading}>
        <ProFormSelect
          name="isValid"
          label={t('是否有效')}
          rules={[{ required: true }]}
          options={
            target?.feedbackType === 'O' ? outsocValidOptions : validOptions
          }
        />
        <ProFormTextArea
          name="remark"
          label={t('备注')}
          fieldProps={{ rows: 3 }}
        />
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
    </ModalForm>
  );
};
