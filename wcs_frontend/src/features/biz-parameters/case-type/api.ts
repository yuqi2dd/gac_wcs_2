import { deleteApi, getApi, postApi } from '@/shared/http';
import type {
  CaseTypeDto,
  CaseTypePreUpdateResponse,
  CaseTypeQueryFilters,
  CaseTypeQueryResponse,
  CaseTypeSaveRequest,
} from './types';

export const queryCaseTypes = (payload: {
  page: number;
  size: number;
  filters?: CaseTypeQueryFilters;
}) =>
  getApi<CaseTypeQueryResponse>('/wcs/task/casetype/query', {
    params: {
      page: payload.page,
      size: payload.size,
      ...(payload.filters ?? {}),
    },
  });

export const getCaseTypePreAdd = () =>
  getApi<void>('/wcs/task/casetype/preadd');

export const createCaseType = (payload: CaseTypeSaveRequest) =>
  postApi<void>('/wcs/task/casetype/add', payload);

export const getCaseTypePreUpdate = (caseTypeId: string) =>
  getApi<CaseTypePreUpdateResponse>('/wcs/task/casetype/preupdate', {
    params: { caseTypeId },
  });

export const updateCaseType = (payload: CaseTypeSaveRequest) =>
  postApi<void>('/wcs/task/casetype/update', payload);

export const getCaseTypeDetail = (caseTypeId: string) =>
  getApi<CaseTypeDto>('/wcs/task/casetype/viewdetail', {
    params: { caseTypeId },
  });

export const deleteCaseType = (caseTypeId: string) =>
  deleteApi<void>(`/wcs/task/casetype/remove/${encodeURIComponent(caseTypeId)}`);
