import { getApi, postApi } from '@/shared/http';
import type {
  CollectionTaskFlagOptionsResponse,
  CollectionTaskFlagRequest,
  CollectionTaskFlagSubmitResponse,
} from './types';

/** 读取 FLAG 标识维护弹窗数据（对齐旧 PreSetFlag）。 */
export const getCollectionTaskFlagOptions = (taskId: string) =>
  getApi<CollectionTaskFlagOptionsResponse>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/flag-options`,
  );

/** 提交 FLAG 标识维护（对齐旧 SetFlag）。 */
export const submitCollectionTaskFlag = (taskId: string, payload: CollectionTaskFlagRequest) =>
  postApi<CollectionTaskFlagSubmitResponse>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/flag`,
    payload,
  );
