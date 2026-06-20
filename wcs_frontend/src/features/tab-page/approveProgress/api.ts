import { getApi } from '@/shared/http';
import type { ApproveProgressTabDto } from './types';

export const getApproveProgressTab = (
  caseId: string,
  page = 1,
  size = 7,
) =>
  getApi<ApproveProgressTabDto>('/case-manager/collection-tasks/tabs/approve-progress', {
    params: {
      caseId,
      page,
      size,
    },
  });
