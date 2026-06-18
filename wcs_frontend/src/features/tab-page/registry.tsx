import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import CollectionHistoryTab from '@/features/tab-page/collectionHistory';
import CaseInfoTab from '@/features/tab-page/caseInfo';
import React from 'react';

export type TaskDetailTabComponent = React.ComponentType<{
  detail: CollectionTaskDetailDto;
}>;

export const taskDetailTabRegistry: Record<string, TaskDetailTabComponent> = {
  tab_caseInfo: CaseInfoTab,
  tab_collectionHistory: CollectionHistoryTab,
};

export const getTaskDetailTabComponent = (tabPageCode?: string | null) => {
  if (!tabPageCode) {
    return undefined;
  }
  return taskDetailTabRegistry[tabPageCode];
};
