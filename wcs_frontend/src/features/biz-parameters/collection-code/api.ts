import { getApi, postApi } from '@/shared/http';
import type {
  CollectionCodeDto,
  CollectionCodePreUpdateResponse,
  CollectionCodeQueryResponse,
  CollectionCodeSaveRequest,
} from './types';

export const queryCollectionCodes = (payload: { page: number; size: number }) =>
  getApi<CollectionCodeQueryResponse>('/wcs/collectioncode/query', {
    params: {
      page: payload.page,
      size: payload.size,
    },
  });

export const getCollectionCodePreAdd = () =>
  getApi<void>('/wcs/collectioncode/preadd');

export const getCollectionCodeDetail = (collectionCodeId: string) =>
  getApi<CollectionCodeDto>('/wcs/collectioncode/detail', {
    params: { collectionCodeId },
  });

export const getCollectionCodePreUpdate = (collectionCodeId: string) =>
  getApi<CollectionCodePreUpdateResponse>('/wcs/collectioncode/preupdate', {
    params: { collectionCodeId },
  });

export const createCollectionCode = (payload: CollectionCodeSaveRequest) =>
  postApi<void>('/wcs/collectioncode/add', payload);

export const updateCollectionCode = (payload: CollectionCodeSaveRequest) =>
  postApi<void>('/wcs/collectioncode/update', payload);

export const deleteCollectionCode = (collectionCodeId: string) =>
  postApi<void>('/wcs/collectioncode/remove', {
    collectionCodeId: [collectionCodeId],
  });

