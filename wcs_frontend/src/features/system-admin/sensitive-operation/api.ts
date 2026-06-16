import { postApi, type PageInfo, type SearchPayload } from '@/shared/http';
import type { SensitiveOperationFilters, SensitiveOperationRecord } from './types';

export const querySensitiveOperations = (
  payload: SearchPayload<SensitiveOperationFilters>,
) => postApi<PageInfo<SensitiveOperationRecord>>('/sensitive-operation/query', payload);
