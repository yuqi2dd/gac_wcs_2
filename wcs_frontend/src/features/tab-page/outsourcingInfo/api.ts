import { getApi } from '@/shared/http';
import type { OutsourcingInfoTabDto } from './types';

export const getOutsourcingInfoTab = (caseId: string, positionId: string) =>
  getApi<OutsourcingInfoTabDto>('/case-manager/collection-tasks/tabs/outsourcing-info', {
    params: {
      caseId,
      positionId,
    },
  });
