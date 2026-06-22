import { Empty, Skeleton } from 'antd';
import React from 'react';
import { useTranslation } from 'react-i18next';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { useWriteoffRepaymentTab } from '@/features/tab-page/writeoffRepayment/useWriteoffRepaymentTab';
import { WriteoffRepaymentPanel } from '@/features/tab-page/writeoffRepayment/WriteoffRepaymentPanel';

const WriteoffRepaymentTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({
  detail,
}) => {
  const { t } = useTranslation();
  const tab = useWriteoffRepaymentTab(detail);

  if (!tab.caseId) {
    return <Empty description={t('缺少案件信息，无法加载核销后还款页签。')} />;
  }

  if (tab.loading && !tab.data) {
    return <Skeleton active paragraph={{ rows: 10 }} />;
  }

  return <WriteoffRepaymentPanel data={tab.data} loading={tab.loading} />;
};

export default WriteoffRepaymentTab;
