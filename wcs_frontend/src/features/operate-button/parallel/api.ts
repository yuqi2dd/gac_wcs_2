import { getApi, postApi } from '@/shared/http';
import type {
  CollectionParallelOptionsResponse,
  CollectionParallelRequest,
} from './types';

/** 并行催收弹窗候选项（级联：阶段 → 队列 → 岗位 → 处理人） */
export const getCollectionTaskParallelOptions = (
  taskId: string,
  stage?: string,
  targetTaskCategoryId?: string,
  targetPositionId?: string,
) =>
  getApi<CollectionParallelOptionsResponse>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/parallel-options`,
    {
      params: {
        ...(stage ? { stage } : {}),
        ...(targetTaskCategoryId ? { targetTaskCategoryId } : {}),
        ...(targetPositionId ? { targetPositionId } : {}),
      },
    },
  );

/** 发起并行催收（ASSIST） */
export const submitCollectionTaskParallel = (
  taskId: string,
  payload: CollectionParallelRequest,
) =>
  postApi<void>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/parallel`,
    payload,
  );
