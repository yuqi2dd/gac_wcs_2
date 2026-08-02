import { getApi, postApi } from '@/shared/http';
import type {
  CollectionTaskStrawOptionsResponse,
  CollectionTaskStrawRequest,
  CollectionTaskStrawSubmitResponse,
} from './types';

/** 读取 STRAW 代购信息弹窗数据（对齐旧 PreUpdate）。 */
export const getCollectionTaskStrawOptions = (taskId: string) =>
  getApi<CollectionTaskStrawOptionsResponse>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/straw-options`,
  );

/** 提交 STRAW 代购信息（对齐旧 Update）。 */
export const submitCollectionTaskStraw = (
  taskId: string,
  payload: CollectionTaskStrawRequest,
) =>
  postApi<CollectionTaskStrawSubmitResponse>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/straw`,
    payload,
  );
