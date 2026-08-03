import { getApi, postApi, type PageInfo, type SearchPayload } from '@/shared/http';
import type {
  CaseTransmitBatchRequest,
  CaseTransmitCheckResponse,
  CaseTransmitFilters,
  CaseTransmitOptions,
  CaseTransmitRecord,
  CaseTransmitResult,
} from './types';

/** 装载查询与转派下拉 */
export const getCaseTransmitOptions = () =>
  getApi<CaseTransmitOptions>('/outsource/case-transmit/options');

/** 分页查询可转派外包案 */
export const queryCaseTransmitList = (
  payload: SearchPayload<CaseTransmitFilters>,
) =>
  postApi<PageInfo<CaseTransmitRecord>>(
    '/outsource/case-transmit/query',
    payload,
  );

/** 转派前校验合同有效期 */
export const checkCaseTransmit = (payload: CaseTransmitBatchRequest) =>
  postApi<CaseTransmitCheckResponse>(
    '/outsource/case-transmit/check',
    payload,
  );

/** 执行批量转派 */
export const submitCaseTransmit = (payload: CaseTransmitBatchRequest) =>
  postApi<CaseTransmitResult>('/outsource/case-transmit/transmit', payload);
