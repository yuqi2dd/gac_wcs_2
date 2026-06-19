import { getApi } from '@/shared/http';
import type { CaseInfoTabDto } from './types';

export const getCaseInfoTab = (
  caseId: string,
  taskId?: string,
  taskCategoryId?: string,
) =>
  getApi<CaseInfoTabDto>('/case-manager/collection-tasks/tabs/case-info', {
    params: {
      caseId,
      ...(taskId ? { taskId } : {}),
      ...(taskCategoryId ? { taskCategoryId } : {}),
    },
  });
