import { getApi } from '@/shared/http';
import type { ViewLitigationInfoTabDto } from './types';

export const getViewLitigationInfoTab = (caseId: string) =>
  getApi<ViewLitigationInfoTabDto>('/case-manager/tabs/view-litigation-info', {
    params: { caseId },
  });
