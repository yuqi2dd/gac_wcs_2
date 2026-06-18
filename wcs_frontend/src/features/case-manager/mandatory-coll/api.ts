import { getApi, postApi } from '@/shared/http';
import type {
  MandatoryCollBatchActionResult,
  MandatoryCollCreatePage,
  MandatoryCollCreateQueryPayload,
  MandatoryCollHistoryRow,
  MandatoryCollManagePage,
  MandatoryCollManageQueryPayload,
  MandatoryCollStageOption,
} from './types';

export const queryMandatoryCollStages = () =>
  getApi<MandatoryCollStageOption[]>('/wcs/case-manager/mandatory-coll/stages');

export const queryMandatoryCollCreatePage = (payload: MandatoryCollCreateQueryPayload) =>
  postApi<MandatoryCollCreatePage>('/wcs/case-manager/mandatory-coll/create/query', payload);

export const submitMandatoryCollCreate = (contractNos: string[], stageTag: string) =>
  postApi<MandatoryCollBatchActionResult>('/wcs/case-manager/mandatory-coll/create/submit', {
    contractNos,
    stageTag,
  });

export const queryMandatoryCollManagePage = (payload: MandatoryCollManageQueryPayload) =>
  postApi<MandatoryCollManagePage>('/wcs/case-manager/mandatory-coll/manage/query', payload);

export const cancelMandatoryColl = (contractNos: string[]) =>
  postApi<MandatoryCollBatchActionResult>('/wcs/case-manager/mandatory-coll/manage/cancel', {
    contractNos,
  });

export const updateMandatoryCollStage = (contractNos: string[], stageTag: string) =>
  postApi<MandatoryCollBatchActionResult>('/wcs/case-manager/mandatory-coll/manage/update-stage', {
    contractNos,
    stageTag,
  });

export const queryMandatoryCollHistory = (contractNo: string) =>
  getApi<MandatoryCollHistoryRow[]>(
    `/wcs/case-manager/mandatory-coll/manage/history/${encodeURIComponent(contractNo)}`,
  );
