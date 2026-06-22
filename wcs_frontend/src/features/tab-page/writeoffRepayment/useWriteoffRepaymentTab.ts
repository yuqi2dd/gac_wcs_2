import { useEffect, useState } from 'react';
import type { CollectionTaskDetailDto } from '@/features/case-manager/collection-tasks/types';
import { getWriteoffRepaymentTab } from '@/features/tab-page/writeoffRepayment/api';
import type { WriteoffRepaymentTabDto } from '@/features/tab-page/writeoffRepayment/types';

export type WriteoffRepaymentTabState = ReturnType<
  typeof useWriteoffRepaymentTab
>;

export function useWriteoffRepaymentTab(detail: CollectionTaskDetailDto) {
  const caseId = detail.caseId;
  const [data, setData] = useState<WriteoffRepaymentTabDto>();
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!caseId) {
      return;
    }
    setLoading(true);
    getWriteoffRepaymentTab(caseId)
      .then(setData)
      .finally(() => setLoading(false));
  }, [caseId]);

  return {
    caseId,
    data,
    loading,
  };
}
