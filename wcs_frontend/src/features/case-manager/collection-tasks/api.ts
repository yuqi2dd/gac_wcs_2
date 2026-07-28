import { getApi, postApi } from '@/shared/http';
import { request } from '@umijs/max';
import { saveBlob } from '@/utils/file';
import type {
  CarInfoImportResult,
  CollectionTaskBatchDesensitizationResponse,
  CollectionTaskDetailDto,
  CollectionTaskNextTaskResponse,
  CollectionTaskQueryRequest,
  CollectionTaskQueryResponse,
  CollectionTaskTransferOptionsResponse,
  CollectionTaskTransferRequest,
} from './types';

export const queryCollectionTasks = (payload: CollectionTaskQueryRequest) =>
  postApi<CollectionTaskQueryResponse>('/case-manager/collection-tasks/query', payload);

export const getCollectionTaskDetail = (
  taskId: string,
  taskCategoryId?: string,
  type?: string,
) =>
  getApi<CollectionTaskDetailDto>(
    `/case-manager/collection-tasks/detail/${encodeURIComponent(taskId)}`,
    {
      params: {
        ...(taskCategoryId ? { taskCategoryId } : {}),
        ...(type ? { type } : {}),
      },
    },
  );

export const getNextCollectionTask = (
  currentTaskId: string,
  payload: CollectionTaskQueryRequest,
) =>
  getApi<CollectionTaskNextTaskResponse>(
    '/case-manager/collection-tasks/next-task',
    {
      params: {
        currentTaskId,
        ...(payload.taskCategoryId ? { taskCategoryId: payload.taskCategoryId } : {}),
        ...(payload.type ? { type: payload.type } : {}),
        ...(payload.bpName ? { bpName: payload.bpName } : {}),
        ...(payload.contractNo ? { contractNo: payload.contractNo } : {}),
        ...(payload.createTime ? { createTime: payload.createTime } : {}),
        ...(payload.province ? { province: payload.province } : {}),
        ...(payload.city ? { city: payload.city } : {}),
        ...(payload.actionCode ? { actionCode: payload.actionCode } : {}),
        ...(payload.overdueDD1 ? { overdueDD1: payload.overdueDD1 } : {}),
        ...(payload.overdueDD2 ? { overdueDD2: payload.overdueDD2 } : {}),
        ...(payload.outstandingAmt1 ? { outstandingAmt1: payload.outstandingAmt1 } : {}),
        ...(payload.outstandingAmt2 ? { outstandingAmt2: payload.outstandingAmt2 } : {}),
        ...(payload.scoreCard1 ? { scoreCard1: payload.scoreCard1 } : {}),
        ...(payload.scoreCard2 ? { scoreCard2: payload.scoreCard2 } : {}),
        ...(payload.m2RiskLevel ? { m2RiskLevel: payload.m2RiskLevel } : {}),
        ...(payload.writeoffStatus ? { writeoffStatus: payload.writeoffStatus } : {}),
        ...(payload.repossStatus ? { repossStatus: payload.repossStatus } : {}),
        ...(payload.agentId ? { agentId: payload.agentId } : {}),
        ...(payload.jlFlag ? { jlFlag: payload.jlFlag } : {}),
        ...(payload.absFlag ? { absFlag: payload.absFlag } : {}),
        ...(payload.lawstep ? { lawstep: payload.lawstep } : {}),
        ...(payload.firstOrderField ? { firstOrderField: payload.firstOrderField } : {}),
        ...(payload.firstSort ? { firstSort: payload.firstSort } : {}),
        ...(payload.secondOrderField ? { secondOrderField: payload.secondOrderField } : {}),
        ...(payload.secondSort ? { secondSort: payload.secondSort } : {}),
      },
    },
  );

export const getCollectionTaskTransferOptions = (
  taskId: string,
  targetTaskCategoryId?: string,
  targetPositionId?: string,
) =>
  getApi<CollectionTaskTransferOptionsResponse>(
    '/case-manager/collection-tasks/transfer-options',
    {
      params: {
        taskId,
        ...(targetTaskCategoryId ? { targetTaskCategoryId } : {}),
        ...(targetPositionId ? { targetPositionId } : {}),
      },
    },
  );

export const transferCollectionTask = (payload: CollectionTaskTransferRequest) =>
  postApi<void>('/case-manager/collection-tasks/transfer', payload);

export const closeManualCollectionTask = (taskId: string) =>
  postApi<void>('/case-manager/collection-tasks/close-manual', { taskId });

export const closeClosingCollectionTask = (taskId: string) =>
  postApi<void>('/case-manager/collection-tasks/close-closing', { taskId });

export const batchApplyCollectionTaskDesensitization = (contractNos: string[]) =>
  postApi<CollectionTaskBatchDesensitizationResponse>(
    '/case-manager/collection-tasks/batch-desensitization',
    { contractNos },
  );

/** 下载车辆信息导入模板 */
export const downloadCarInfoImportTemplate = async () => {
  const response = await request<Blob>('/case-manager/collection-tasks/car-info-import/template', {
    method: 'GET',
    responseType: 'blob',
    getResponse: true,
    skipErrorHandler: true,
  });

  if (response.status < 200 || response.status >= 300) {
    let message = '模板下载失败';
    try {
      const payload = await response.data.text();
      const parsed = JSON.parse(payload) as { message?: string };
      message = parsed.message || message;
    } catch {
      // ignore
    }
    throw new Error(message);
  }

  const contentDisposition = String(response.headers?.['content-disposition'] ?? '');
  const utf8Match = contentDisposition.match(/filename\*=UTF-8''([^;]+)/i);
  const plainMatch = contentDisposition.match(/filename="?([^"]+)"?/i);
  const fileName = utf8Match?.[1]
    ? decodeURIComponent(utf8Match[1])
    : plainMatch?.[1] || 'CarInfoImportTemplate.xls';
  saveBlob(response.data, fileName);
};

/**
 * 上传并导入车辆信息。
 * 使用原始 FormData，由浏览器自动带 multipart boundary。
 */
export const importCarInfo = async (
  file: File,
  taskCategoryId: string,
  type: string,
): Promise<CarInfoImportResult> => {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('taskCategoryId', taskCategoryId);
  formData.append('type', type);

  const response = await request<{
    success: boolean;
    code: number;
    message: string;
    data: CarInfoImportResult;
  }>('/case-manager/collection-tasks/car-info-import', {
    method: 'POST',
    data: formData,
    headers: {},
  });

  if (!response.success || response.code !== 200) {
    throw new Error(response.message || '车辆信息导入失败');
  }
  return response.data;
};
