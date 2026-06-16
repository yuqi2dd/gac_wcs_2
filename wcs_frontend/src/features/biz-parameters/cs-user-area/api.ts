import { getApi, postApi } from '@/shared/http';
import type {
  CsUserAreaPreAddResponse,
  CsUserAreaPreUpdateResponse,
  CsUserAreaQueryResponse,
  CsUserAreaRemoveRequest,
  CsUserAreaSaveRequest,
  CsUserAreaUpdateRequest,
  CsUserAreaUsersByPositionResponse,
} from './types';

export const queryCsUserAreas = (payload: {
  page: number;
  size: number;
  userId?: string;
}) =>
  getApi<CsUserAreaQueryResponse>('/wcs/csuserarea/query', {
    params: payload,
  });

export const getCsUserAreaPreAdd = () =>
  getApi<CsUserAreaPreAddResponse>('/wcs/csuserarea/preadd');

export const getCsUserAreaUsersByPosition = (positionId: string) =>
  getApi<CsUserAreaUsersByPositionResponse>('/wcs/csuserarea/users-by-position', {
    params: { positionId },
  });

export const getCsUserAreaPreUpdate = (payload: {
  userId: string;
  areaCode: string;
  taskCategory: string;
  positionId: string;
  type: string;
  outsourceLitigaFlag: string;
}) =>
  getApi<CsUserAreaPreUpdateResponse>('/wcs/csuserarea/preupdate', {
    params: payload,
  });

export const createCsUserArea = (payload: CsUserAreaSaveRequest) =>
  postApi<void>('/wcs/csuserarea/add', payload);

export const updateCsUserArea = (payload: CsUserAreaUpdateRequest) =>
  postApi<void>('/wcs/csuserarea/update', payload);

export const removeCsUserArea = (payload: CsUserAreaRemoveRequest) =>
  postApi<void>('/wcs/csuserarea/remove', payload);
