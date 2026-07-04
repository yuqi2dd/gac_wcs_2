import { ProDescriptions } from '@ant-design/pro-components';
import type { FeeWaiveoffCancelDetail } from '@/features/tab-page/feeWaiveoff/types';
import { Modal } from 'antd';
import React from 'react';
import { useTranslation } from 'react-i18next';

export type CancelDetailModalProps = {
  detail?: FeeWaiveoffCancelDetail;
  onClose: () => void;
};

export const CancelDetailModal: React.FC<CancelDetailModalProps> = ({ detail, onClose }) => {
  const { t } = useTranslation();

  return (
    <Modal open={!!detail} title={t('取消申请详情')} footer={null} onCancel={onClose}>
      <ProDescriptions
        column={1}
        size="small"
        dataSource={{
          cancelUser: detail?.cancelUser || '-',
          cancelTime: detail?.cancelTime || '-',
          cancelReason: detail?.cancelReason || '-',
        }}
        columns={[
          { title: t('取消人'), dataIndex: 'cancelUser' },
          { title: t('取消时间'), dataIndex: 'cancelTime' },
          { title: t('取消原因'), dataIndex: 'cancelReason' },
        ]}
      />
    </Modal>
  );
};
