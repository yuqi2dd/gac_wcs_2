import { postApi, type PageInfo, type SearchPayload } from '@/shared/http';
import type { ParallelRecordFilters, ParallelRecordRecord } from './types';

export const queryParallelRecords = (
  payload: SearchPayload<ParallelRecordFilters>,
) =>
  postApi<PageInfo<ParallelRecordRecord>>(
    '/wcs/case-manager/parallel-records/query',
    payload,
  );
