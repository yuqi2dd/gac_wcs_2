import { getApi, postApi } from '@/shared/http';
import type {
  CollectionCodeDto,
  CollectionCodePreUpdateResponse,
  CollectionCodeQueryResponse,
  CollectionCodeSaveRequest,
} from './types';

export const queryCollectionCodes = (payload: { page: number; size: number }) =>
  getApi<CollectionCodeQueryResponse>('/collectioncode/query', {
    params: {
      page: payload.page,
      size: payload.size,
    },
  });

export const getCollectionCodePreAdd = () =>
  getApi<void>('/collectioncode/preadd');

export const getCollectionCodeDetail = (collectionCodeId: string) =>
  getApi<CollectionCodeDto>('/collectioncode/detail', {
    params: { collectionCodeId },
  });

export const getCollectionCodePreUpdate = (collectionCodeId: string) =>
  getApi<CollectionCodePreUpdateResponse>('/collectioncode/preupdate', {
    params: { collectionCodeId },
  });

export const createCollectionCode = (payload: CollectionCodeSaveRequest) =>
  postApi<void>('/collectioncode/add', payload);

export const updateCollectionCode = (payload: CollectionCodeSaveRequest) =>
  postApi<void>('/collectioncode/update', payload);

export const deleteCollectionCode = (collectionCodeId: string) =>
  postApi<void>('/collectioncode/remove', {
    collectionCodeId: [collectionCodeId],
  });

