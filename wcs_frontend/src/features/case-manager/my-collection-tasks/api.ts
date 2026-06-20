import type { CollectionTaskNextTaskResponse } from '@/features/case-manager/collection-tasks/types';
import { getApi, postApi } from '@/shared/http';
import type {
  MyCollectionTaskQueryRequest,
  MyCollectionTaskQueryResponse,
} from './types';

export const queryMyCollectionTasks = (payload: MyCollectionTaskQueryRequest) =>
  postApi<MyCollectionTaskQueryResponse>('/case-manager/case-entrust-handling/query', payload);

export const getNextMyCollectionTask = (currentTaskId: string) =>
  getApi<CollectionTaskNextTaskResponse>('/case-manager/case-entrust-handling/next-task', {
    params: { currentTaskId },
  });
