import {
  deleteApi,
  getApi,
  postApi,
  putApi,
  type PageInfo,
  type SearchPayload,
} from '@/shared/http';
import type {
  ModelTypeCreatePayload,
  ModelTypeFilters,
  ModelTypeRecord,
  ModelTypeUpdatePayload,
} from './types';

export const queryModelTypes = (payload: SearchPayload<ModelTypeFilters>) =>
  postApi<PageInfo<ModelTypeRecord>>('/model-type/query', payload);

export const getModelTypeDetail = (modelTypeId: string) =>
  getApi<ModelTypeRecord>(`/model-type/detail/${encodeURIComponent(modelTypeId)}`);

export const getModelTypeOptions = () => getApi<ModelTypeRecord[]>('/model-type/options');

export const createModelType = (payload: ModelTypeCreatePayload) =>
  postApi<void>('/model-type/create', payload);

export const updateModelType = (
  modelTypeId: string,
  payload: ModelTypeUpdatePayload,
) =>
  putApi<void>(`/model-type/update/${encodeURIComponent(modelTypeId)}`, payload);

export const deleteModelType = (modelTypeId: string) =>
  deleteApi<void>(`/model-type/delete/${encodeURIComponent(modelTypeId)}`);
