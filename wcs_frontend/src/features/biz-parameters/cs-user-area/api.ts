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
  getApi<CsUserAreaQueryResponse>('/csuserarea/query', {
    params: payload,
  });

export const getCsUserAreaPreAdd = () =>
  getApi<CsUserAreaPreAddResponse>('/csuserarea/preadd');

export const getCsUserAreaUsersByPosition = (positionId: string) =>
  getApi<CsUserAreaUsersByPositionResponse>('/csuserarea/users-by-position', {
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
  getApi<CsUserAreaPreUpdateResponse>('/csuserarea/preupdate', {
    params: payload,
  });

export const createCsUserArea = (payload: CsUserAreaSaveRequest) =>
  postApi<void>('/csuserarea/add', payload);

export const updateCsUserArea = (payload: CsUserAreaUpdateRequest) =>
  postApi<void>('/csuserarea/update', payload);

export const removeCsUserArea = (payload: CsUserAreaRemoveRequest) =>
  postApi<void>('/csuserarea/remove', payload);
