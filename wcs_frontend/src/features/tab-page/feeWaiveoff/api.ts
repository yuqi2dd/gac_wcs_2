import { getApi, postApi } from '@/shared/http';
import type {
  FeeWaiveoffApplyRequest,
  FeeWaiveoffCancelDetail,
  FeeWaiveoffCancelRequest,
  FeeWaiveoffTabDto,
} from './types';

const BASE_URL = '/case-manager/collection-tasks/tabs/fee-waiveoff';

export const getFeeWaiveoffTab = (taskId: string, caseId: string, contractId: string) =>
  getApi<FeeWaiveoffTabDto>(`${BASE_URL}/detail`, {
    params: { taskId, caseId, contractId },
  });

export const applyFeeWaiveoff = (payload: FeeWaiveoffApplyRequest) =>
  postApi<void>(`${BASE_URL}/apply`, payload);

export const cancelFeeWaiveoff = (payload: FeeWaiveoffCancelRequest) =>
  postApi<void>(`${BASE_URL}/cancel`, payload);

export const getFeeWaiveoffCancelDetail = (waiveoffId: string) =>
  getApi<FeeWaiveoffCancelDetail>(`${BASE_URL}/cancel/${waiveoffId}`);

export const resyncFeeWaiveoff = (waiveoffId: string) =>
  postApi<void>(`${BASE_URL}/resync/${waiveoffId}`);
