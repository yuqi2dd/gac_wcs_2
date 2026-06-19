import { getApi } from '@/shared/http';
import type { RepaymentPlanTabDto } from './types';

export const getRepaymentPlanTab = (
  caseId: string,
  taskId?: string,
  taskCategoryId?: string,
) =>
  getApi<RepaymentPlanTabDto>('/wcs/case-manager/collection-tasks/tabs/repayment-plan', {
    params: {
      caseId,
      ...(taskId ? { taskId } : {}),
      ...(taskCategoryId ? { taskCategoryId } : {}),
    },
  });
