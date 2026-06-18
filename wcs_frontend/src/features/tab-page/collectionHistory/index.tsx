import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { Alert } from 'antd';
import React from 'react';
import { useTranslation } from 'react-i18next';

const CollectionHistoryTab: React.FC<{ detail: CollectionTaskDetailDto }> = ({ detail }) => {
  const { t } = useTranslation();
  return (
    <Alert
      type="info"
      showIcon
      message={t('该旧系统页签已识别，但新系统承载页暂未迁移。')}
      description={detail.caseId || detail.taskId}
    />
  );
};

export default CollectionHistoryTab;
