import { getApi, postApi } from '@/shared/http';
import type {
  CollectionStageTransferOptionsResponse,
  CollectionStageTransferRequest,
} from './types';

/** 转阶段申请弹窗候选项（对齐旧 StageTransfer.PreStageTransfer） */
export const getCollectionTaskStageTransferOptions = (taskId: string) =>
  getApi<CollectionStageTransferOptionsResponse>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/stage-transfer-options`,
  );

/** 提交转阶段申请（对齐旧 Check + StageTransfer） */
export const submitCollectionTaskStageTransfer = (
  taskId: string,
  payload: CollectionStageTransferRequest,
) =>
  postApi<void>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/stage-transfer`,
    payload,
  );
