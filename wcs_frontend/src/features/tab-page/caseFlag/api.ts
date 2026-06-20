import { getApi } from '@/shared/http';
import type { CaseFlagTabDto } from './types';

export const getCaseFlagTab = (
  caseId: string,
  taskId?: string,
  taskCategoryId?: string,
) =>
  getApi<CaseFlagTabDto>('/case-manager/collection-tasks/tabs/case-flag', {
    params: {
      caseId,
      ...(taskId ? { taskId } : {}),
      ...(taskCategoryId ? { taskCategoryId } : {}),
    },
  });
