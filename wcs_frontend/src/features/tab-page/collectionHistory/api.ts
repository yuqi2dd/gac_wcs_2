import { getApi, postApi } from '@/shared/http';
import type {
  CollectionHistoryFilter,
  CollectionHistoryMemoSaveRequest,
  CollectionHistoryMemoDto,
  CollectionHistoryTabDto,
} from './types';

export const getCollectionHistoryTab = (
  caseId: string,
  filters?: Partial<CollectionHistoryFilter>,
) =>
  getApi<CollectionHistoryTabDto>('/wcs/case-manager/collection-tasks/tabs/collection-history', {
    params: {
      caseId,
      ...(filters?.userIdKeyword ? { userIdKeyword: filters.userIdKeyword } : {}),
      ...(filters?.actionCodeKeyword ? { actionCodeKeyword: filters.actionCodeKeyword } : {}),
      ...(filters?.memoKeyword ? { memoKeyword: filters.memoKeyword } : {}),
      ...(filters?.collectionDateFrom ? { collectionDateFrom: filters.collectionDateFrom } : {}),
      ...(filters?.collectionDateTo ? { collectionDateTo: filters.collectionDateTo } : {}),
    },
  });

export const saveCollectionHistoryMemo = (payload: CollectionHistoryMemoSaveRequest) =>
  postApi<CollectionHistoryMemoDto>(
    '/wcs/case-manager/collection-tasks/tabs/collection-history/memo',
    payload,
  );
