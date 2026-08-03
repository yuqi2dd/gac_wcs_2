import { request } from '@umijs/max';
import { getApi, postApi } from '@/shared/http';
import { saveBlob } from '@/utils/file';
import type {
  AssignResponse,
  CheckAssignResponse,
  PreAssignResponse,
  RegionQueryResponse,
  ResultOptionsResponse,
  ResultQueryRequest,
  ResultQueryResponse,
  UpdatePlacTypeResponse,
  UpdatePositionBatchResponse,
} from './types';

type BlobDownloadResponse = {
  data: Blob;
  headers?: Record<string, string>;
};

/** 区域汇总与预派案数量。 */
export const queryRegions = () =>
  getApi<RegionQueryResponse>('/outsource/assign-batch/regions');

/** 结果页下拉选项。 */
export const getResultOptions = () =>
  getApi<ResultOptionsResponse>('/outsource/assign-batch/options');

/** 对勾选区域执行预派案。 */
export const preAssign = (regionCode: string, dueDate: string) =>
  postApi<PreAssignResponse>('/outsource/assign-batch/pre-assign', {
    regionCode,
    dueDate,
  });

/** 分页查询预派案结果。 */
export const queryResult = (payload: ResultQueryRequest) =>
  postApi<ResultQueryResponse>('/outsource/assign-batch/result/query', payload);

/** 单笔改岗位。 */
export const updatePosition = (caseId: string, positionId: string) =>
  postApi<void>('/outsource/assign-batch/update-position', { caseId, positionId });

/** 批量改岗位。 */
export const updatePositionBatch = (caseIds: string[], positionId: string) =>
  postApi<UpdatePositionBatchResponse>('/outsource/assign-batch/update-position-batch', {
    caseIds,
    positionId,
  });

/** 单笔改退案日期。 */
export const updateDueDate = (caseId: string, dueDate: string) =>
  postApi<void>('/outsource/assign-batch/update-due-date', { caseId, dueDate });

/** 批量改退案日期。 */
export const updateDueDateBatch = (caseIds: string[], dueDate: string) =>
  postApi<void>('/outsource/assign-batch/update-due-date-batch', { caseIds, dueDate });

/** 单笔改外包类型。 */
export const updatePlacType = (caseId: string, placType: string) =>
  postApi<UpdatePlacTypeResponse>('/outsource/assign-batch/update-plac-type', {
    caseId,
    placType,
  });

/** 批量改外包类型。 */
export const updatePlacTypeBatch = (caseIds: string[], placType: string) =>
  postApi<void>('/outsource/assign-batch/update-plac-type-batch', { caseIds, placType });

/** 派案前合同有效期校验。 */
export const checkAssign = (type: 'ALL' | 'PART', caseIds: string[]) =>
  postApi<CheckAssignResponse>('/outsource/assign-batch/check-assign', { type, caseIds });

/** 确认派案。 */
export const assignCases = (type: 'ALL' | 'PART', caseIds: string[]) =>
  postApi<AssignResponse>('/outsource/assign-batch/assign', { type, caseIds });

/** 取消预派案。 */
export const cancelAssign = (caseIds: string[]) =>
  postApi<void>('/outsource/assign-batch/cancel', { caseIds });

/** 导出派案结果。 */
export const downloadAssignResult = async (caseIds: string[]) => {
  const response = (await request<Blob>('/outsource/assign-batch/download', {
    method: 'POST',
    data: { caseIds },
    responseType: 'blob',
    getResponse: true,
  })) as BlobDownloadResponse;

  const disposition =
    response.headers?.['content-disposition'] ||
    response.headers?.['Content-Disposition'] ||
    '';
  const matched = /filename\*?=(?:UTF-8''|")?([^";]+)/i.exec(disposition);
  const fileName = matched
    ? decodeURIComponent(matched[1].replace(/"/g, ''))
    : `批量派案结果_${new Date().toISOString().slice(0, 10)}.xls`;
  saveBlob(response.data, fileName);
};
