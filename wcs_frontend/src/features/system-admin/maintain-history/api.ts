import { postApi, type PageInfo, type SearchPayload } from '@/shared/http';
import type { MaintainHistoryFilters, MaintainHistoryRecord } from './types';

export const queryMaintainHistory = (
  payload: SearchPayload<MaintainHistoryFilters>,
) =>
  postApi<PageInfo<MaintainHistoryRecord>>('/maintain-history/query', payload);

