import { getApi, postApi } from '@/shared/http';
import type {
  CollectionTaskTransferOptionsResponse,
  CollectionTaskTransferRequest,
} from './types';

/** 转发弹窗候选项（级联：队列 → 岗位 → 用户） */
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

/** 执行任务转发（TRANS）：关旧建新 */
export const transferCollectionTask = (payload: CollectionTaskTransferRequest) =>
  postApi<void>('/case-manager/collection-tasks/transfer', payload);
