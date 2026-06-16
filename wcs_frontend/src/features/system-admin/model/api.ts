import {
  deleteApi,
  getApi,
  getApi as get,
  postApi,
  putApi,
  type PageInfo,
  type SearchPayload,
} from '@/shared/http';
import type { ModelTypeRecord } from '../model-type/types';
import type {
  ModelCreatePayload,
  ModelFilters,
  ModelRecord,
  ModelUpdatePayload,
} from './types';

export const queryModels = (payload: SearchPayload<ModelFilters>) =>
  postApi<PageInfo<ModelRecord>>('/model/query', payload);

export const getModelDetail = (modelId: string) =>
  getApi<ModelRecord>(`/model/detail/${encodeURIComponent(modelId)}`);

export const createModel = (payload: ModelCreatePayload) =>
  postApi<void>('/model/create', payload);

export const updateModel = (modelId: string, payload: ModelUpdatePayload) =>
  putApi<void>(`/model/update/${encodeURIComponent(modelId)}`, payload);

export const deleteModel = (modelId: string) =>
  deleteApi<void>(`/model/delete/${encodeURIComponent(modelId)}`);

export const getModelTypeOptions = async () => {
  const options = await get<ModelTypeRecord[]>('/model-type/options');
  return options.map((item) => ({
    label:
      item.modeltypeNameI18N ||
      item.modeltypeName ||
      item.modeltypeNameEn ||
      item.modelTypeId,
    value: item.modelTypeId,
  }));
};
