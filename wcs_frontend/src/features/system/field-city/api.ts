import { deleteApi, getApi, postApi, putApi } from '@/shared/http';
import type {
  FieldCityCreatePayload,
  FieldCityDetail,
  FieldCityInitResponse,
  FieldCityMappingType,
  FieldCityPreAddResponse,
  FieldCityQueryResponse,
  FieldCityUpdatePayload,
} from './types';

export const getFieldCityInit = (mappingType: FieldCityMappingType) =>
  getApi<FieldCityInitResponse>('/field-city/init', {
    params: { mappingType },
  });

export const queryFieldCityMappings = (payload: {
  mappingType: FieldCityMappingType;
  cityCode?: string;
  pageIndex?: number;
  pageSize?: number;
}) =>
  getApi<FieldCityQueryResponse>('/field-city/mappings', {
    params: payload,
  });

export const getFieldCityPreAdd = (
  mappingType: FieldCityMappingType,
  cityCode: string,
) =>
  getApi<FieldCityPreAddResponse>('/field-city/pre-add', {
    params: { mappingType, cityCode },
  });

export const getFieldCityDetail = (
  mappingType: FieldCityMappingType,
  cityCode: string,
  positionId: string,
) =>
  getApi<FieldCityDetail>(
    `/field-city/detail/${encodeURIComponent(cityCode)}/${encodeURIComponent(positionId)}`,
    {
      params: { mappingType },
    },
  );

export const createFieldCityMapping = (payload: FieldCityCreatePayload) =>
  postApi<void>('/field-city/create', payload);

export const updateFieldCityMapping = (
  cityCode: string,
  positionId: string,
  payload: FieldCityUpdatePayload,
) =>
  putApi<void>(
    `/field-city/update/${encodeURIComponent(cityCode)}/${encodeURIComponent(positionId)}`,
    payload,
  );

export const deleteFieldCityMapping = (
  mappingType: FieldCityMappingType,
  cityCode: string,
  positionId: string,
) =>
  deleteApi<void>(
    `/field-city/delete/${encodeURIComponent(cityCode)}/${encodeURIComponent(positionId)}`,
    {
      params: { mappingType },
    },
  );
