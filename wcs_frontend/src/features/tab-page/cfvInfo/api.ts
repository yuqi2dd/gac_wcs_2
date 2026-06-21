import { deleteApi, getApi, postApi, putApi } from '@/shared/http';
import type {
  CfvInfoRecordRow,
  CfvInfoRecordSavePayload,
  CfvInfoSavePayload,
  CfvInfoTabDto,
} from './types';

export const getCfvInfoTab = (
  caseId: string,
  taskId?: string,
  taskCategoryId?: string,
) =>
  getApi<CfvInfoTabDto>('/case-manager/collection-tasks/tabs/cfv-info', {
    params: {
      caseId,
      ...(taskId ? { taskId } : {}),
      ...(taskCategoryId ? { taskCategoryId } : {}),
    },
  });

export const saveCfvInfoTab = (
  payload: CfvInfoSavePayload,
  taskId?: string,
  taskCategoryId?: string,
) =>
  putApi<CfvInfoTabDto>('/case-manager/collection-tasks/tabs/cfv-info', payload, {
    params: {
      ...(taskId ? { taskId } : {}),
      ...(taskCategoryId ? { taskCategoryId } : {}),
    },
  });

export const createCfvInfoRecord = (payload: CfvInfoRecordSavePayload) =>
  postApi<CfvInfoRecordRow>('/case-manager/collection-tasks/tabs/cfv-info/records', payload);

export const updateCfvInfoRecord = (
  cfvRecordId: string,
  payload: CfvInfoRecordSavePayload,
) =>
  putApi<CfvInfoRecordRow>(
    `/case-manager/collection-tasks/tabs/cfv-info/records/${encodeURIComponent(cfvRecordId)}`,
    payload,
  );

export const deleteCfvInfoRecord = (caseId: string, cfvRecordId: string) =>
  deleteApi<void>(
    `/case-manager/collection-tasks/tabs/cfv-info/records/${encodeURIComponent(cfvRecordId)}`,
    {
      params: { caseId },
    },
  );
