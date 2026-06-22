import { Empty, Skeleton } from 'antd';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { FeedbackModal } from '@/features/tab-page/infoRepair/components/FeedbackModal';
import { RecordFormModal } from '@/features/tab-page/infoRepair/components/RecordFormModal';
import { InfoRepairPanel } from '@/features/tab-page/infoRepair/InfoRepairPanel';
import { useInfoRepairTab } from '@/features/tab-page/infoRepair/useInfoRepairTab';

/**
 * 信息修复页签入口：负责空态/骨架屏，并组装视图层与弹窗层。
 */
const InfoRepairTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({
  detail,
}) => {
  const { t } = useTranslation();
  const tab = useInfoRepairTab(detail);

  if (!tab.caseId) {
    return <Empty description={t('缺少案件信息，无法加载信息修复页签。')} />;
  }

  if (tab.loading && !tab.data) {
    return <Skeleton active paragraph={{ rows: 8 }} />;
  }

  return (
    <>
      <InfoRepairPanel tab={tab} />
      <RecordFormModal {...tab.recordModal} />
      <FeedbackModal
        {...tab.feedbackModal}
        compactTableLocale={tab.compactTableLocale}
      />
    </>
  );
};

export default InfoRepairTab;
