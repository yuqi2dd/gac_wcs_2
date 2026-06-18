import { getApi, postApi } from '@/shared/http';
import type {
  CollectionTaskBatchDesensitizationResponse,
  CollectionTaskDetailDto,
  CollectionTaskNextTaskResponse,
  CollectionTaskQueryRequest,
  CollectionTaskQueryResponse,
  CollectionTaskTransferOptionsResponse,
  CollectionTaskTransferRequest,
} from './types';

export const queryCollectionTasks = (payload: CollectionTaskQueryRequest) =>
  postApi<CollectionTaskQueryResponse>('/wcs/case-manager/collection-tasks/query', payload);

export const getCollectionTaskDetail = (
  taskId: string,
  taskCategoryId?: string,
  type?: string,
) =>
  getApi<CollectionTaskDetailDto>(
    `/wcs/case-manager/collection-tasks/detail/${encodeURIComponent(taskId)}`,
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
    '/wcs/case-manager/collection-tasks/next-task',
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
    '/wcs/case-manager/collection-tasks/transfer-options',
    {
      params: {
        taskId,
        ...(targetTaskCategoryId ? { targetTaskCategoryId } : {}),
        ...(targetPositionId ? { targetPositionId } : {}),
      },
    },
  );

export const transferCollectionTask = (payload: CollectionTaskTransferRequest) =>
  postApi<void>('/wcs/case-manager/collection-tasks/transfer', payload);

export const closeManualCollectionTask = (taskId: string) =>
  postApi<void>('/wcs/case-manager/collection-tasks/close-manual', { taskId });

export const closeClosingCollectionTask = (taskId: string) =>
  postApi<void>('/wcs/case-manager/collection-tasks/close-closing', { taskId });

export const batchApplyCollectionTaskDesensitization = (contractNos: string[]) =>
  postApi<CollectionTaskBatchDesensitizationResponse>(
    '/wcs/case-manager/collection-tasks/batch-desensitization',
    { contractNos },
  );
