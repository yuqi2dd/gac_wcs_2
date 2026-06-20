import { getApi } from '@/shared/http';
import type { CmsHistoryTabDto } from './types';

export const getCmsHistoryTab = (
  caseId: string,
  contractId?: string | null,
  contractNo?: string | null,
) =>
  getApi<CmsHistoryTabDto>('/case-manager/collection-tasks/tabs/cms-history', {
    params: {
      caseId,
      ...(contractId ? { contractId } : {}),
      ...(contractNo ? { contractNo } : {}),
    },
  });
