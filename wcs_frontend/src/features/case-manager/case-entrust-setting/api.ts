import { getApi, postApi } from '@/shared/http';
import type {
  CaseEntrustPreloadRequest,
  CaseEntrustPreloadResponse,
  CaseEntrustSettingInitResponse,
  CaseEntrustSettingQueryRequest,
  CaseEntrustSettingQueryResponse,
  CaseEntrustSubmitRequest,
} from './types';

export const getCaseEntrustSettingInit = () =>
  getApi<CaseEntrustSettingInitResponse>('/case-manager/case-entrust-setting/init');

export const queryCaseEntrustSettings = (payload: CaseEntrustSettingQueryRequest) =>
  postApi<CaseEntrustSettingQueryResponse>('/case-manager/case-entrust-setting/query', payload);

export const preloadCaseEntrustUsers = (payload: CaseEntrustPreloadRequest) =>
  postApi<CaseEntrustPreloadResponse>('/case-manager/case-entrust-setting/pre-entrust', payload);

export const submitCaseEntrust = (payload: CaseEntrustSubmitRequest) =>
  postApi<void>('/case-manager/case-entrust-setting/entrust', payload);

export const cancelCaseEntrust = (taskIds: string[]) =>
  postApi<void>('/case-manager/case-entrust-setting/cancel', { taskIds });
