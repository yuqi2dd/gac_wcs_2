import { postApi, type PageInfo, type SearchPayload } from '@/shared/http';
import type { SmsRecordFilters, SmsRecordRow } from './types';

/** 分页查询短信日志记录 */
export const querySmsRecord = (payload: SearchPayload<SmsRecordFilters>) =>
  postApi<PageInfo<SmsRecordRow>>('/sms-record/query', payload);
