import { getApi } from '@/shared/http';
import type { WriteoffRepaymentTabDto } from './types';

export const getWriteoffRepaymentTab = (caseId: string) =>
  getApi<WriteoffRepaymentTabDto>('/case-manager/tabs/writeoff-repayment', {
    params: { caseId },
  });
