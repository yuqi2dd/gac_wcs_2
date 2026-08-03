import { getApi, postApi, type PageInfo, type SearchPayload } from '@/shared/http';
import type {
  AmountTypeModifyBatchRequest,
  AmountTypeModifyBatchResult,
  AmountTypeModifyFilters,
  AmountTypeModifyInit,
  AmountTypeModifyRecord,
} from './types';

const BASE = '/outsource/amount-type-modify';

/** 装载查询页下拉与当前用户/岗位 */
export const getAmountTypeModifyInit = () =>
  getApi<AmountTypeModifyInit>(`${BASE}/init`);

/** 分页查询可修改金额类型的外包案件 */
export const queryAmountTypeModifyList = (
  payload: SearchPayload<AmountTypeModifyFilters>,
) => postApi<PageInfo<AmountTypeModifyRecord>>(`${BASE}/query`, payload);

/** 批量修改委外金额类型并重算金额 */
export const submitAmountTypeModify = (payload: AmountTypeModifyBatchRequest) =>
  postApi<AmountTypeModifyBatchResult>(`${BASE}/modify`, payload);
