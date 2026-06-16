import { postApi, type PageInfo, type SearchPayload } from '@/shared/http';
import type { LogonHisFilters, LogonHisRecord } from './types';

export const queryLogonHis = (payload: SearchPayload<LogonHisFilters>) =>
  postApi<PageInfo<LogonHisRecord>>('/logon-his/query', payload);
