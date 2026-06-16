import {
  deleteApi,
  getApi,
  postApi,
  putApi,
  type PageInfo,
  type SearchPayload,
} from '@/shared/http';
import type {
  SystemParamCreatePayload,
  SystemParamFilters,
  SystemParamOptions,
  SystemParamRecord,
  SystemParamUpdatePayload,
} from './types';

export const querySystemParams = (payload: SearchPayload<SystemParamFilters>) =>
  postApi<PageInfo<SystemParamRecord>>('/system-param/query', payload);

export const getSystemParamDetail = (
  orgId: string,
  taskTypeId: string,
  paramName: string,
) =>
  getApi<SystemParamRecord>(
    `/system-param/detail/${encodeURIComponent(orgId)}/${encodeURIComponent(taskTypeId)}/${encodeURIComponent(paramName)}`,
  );

export const getSystemParamOptions = () =>
  getApi<SystemParamOptions>('/system-param/options');

export const createSystemParam = (payload: SystemParamCreatePayload) =>
  postApi<void>('/system-param/create', payload);

export const updateSystemParam = (
  orgId: string,
  taskTypeId: string,
  paramName: string,
  payload: SystemParamUpdatePayload,
) =>
  putApi<void>(
    `/system-param/update/${encodeURIComponent(orgId)}/${encodeURIComponent(taskTypeId)}/${encodeURIComponent(paramName)}`,
    payload,
  );

export const deleteSystemParam = (
  orgId: string,
  taskTypeId: string,
  paramName: string,
) =>
  deleteApi<void>(
    `/system-param/delete/${encodeURIComponent(orgId)}/${encodeURIComponent(taskTypeId)}/${encodeURIComponent(paramName)}`,
  );
