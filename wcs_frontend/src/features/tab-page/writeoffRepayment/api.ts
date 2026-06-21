import { getApi } from '@/shared/http';
import type { WriteoffRepaymentTabDto } from './types';

export const getWriteoffRepaymentTab = (
  caseId: string,
  taskId?: string,
  taskCategoryId?: string,
) =>
  getApi<WriteoffRepaymentTabDto>('/case-manager/tabs/writeoff-repayment', {
    params: {
      caseId,
      ...(taskId ? { taskId } : {}),
      ...(taskCategoryId ? { taskCategoryId } : {}),
    },
  });
