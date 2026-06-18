import { deleteApi, getApi, postApi } from '@/shared/http';
import type {
  CollectionHistoryDetail,
  CollectionHistoryRuntimeParams,
} from './types';

export const getCollectionHistoryDetail = (params: CollectionHistoryRuntimeParams) =>
  getApi<CollectionHistoryDetail>('/wcs/tab-page/collection-history/detail', {
    params: {
      caseId: params.caseId,
      ...(params.taskId ? { taskId: params.taskId } : {}),
      ...(params.taskCategoryId ? { taskCategoryId: params.taskCategoryId } : {}),
      ...(params.contractNo ? { contractNo: params.contractNo } : {}),
      ...(params.isCaseView ? { isCaseView: params.isCaseView } : {}),
      ...(params.userid ? { userid: params.userid } : {}),
      ...(params.actionCode ? { actionCode: params.actionCode } : {}),
      ...(params.memo ? { memo: params.memo } : {}),
      ...(params.collectionDate1 ? { collectionDate1: params.collectionDate1 } : {}),
      ...(params.collectionDate2 ? { collectionDate2: params.collectionDate2 } : {}),
    },
  });

export const saveCollectionHistoryMemo = (payload: {
  caseId: string;
  memoContent?: string;
}) => postApi<void>('/wcs/tab-page/collection-history/memo', payload);

export const deleteCollectionHistoryMemo = (caseId: string) =>
  deleteApi<void>('/wcs/tab-page/collection-history/memo', {
    params: { caseId },
  });
