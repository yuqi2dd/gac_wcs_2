import { getApi, postApi } from '@/shared/http';
import type {
  AttachmentTypeRecord,
  AttachmentTypeRemovePayload,
  AttachmentTypeSavePayload,
  CityRegionRecord,
  CityRegionRemovePayload,
  CityRegionSavePayload,
  ClientGroupCodeRecord,
  ClientGroupCodeRemovePayload,
  ClientGroupCodeSavePayload,
  EntityQueryResponse,
  FraudFlagRecord,
  FraudFlagRemovePayload,
  FraudFlagSavePayload,
} from './types';

export const queryAttachmentTypes = (payload: { page: number; size: number }) =>
  getApi<EntityQueryResponse<AttachmentTypeRecord>>(
    '/systementity/attachmenttype/query',
    { params: payload },
  );

export const getAttachmentTypeDetail = (typId: string) =>
  getApi<AttachmentTypeRecord>('/systementity/attachmenttype/detail', {
    params: { typId },
  });

export const createAttachmentType = (payload: AttachmentTypeSavePayload) =>
  postApi<void>('/systementity/attachmenttype/add', payload);

export const updateAttachmentType = (payload: AttachmentTypeSavePayload) =>
  postApi<void>('/systementity/attachmenttype/update', payload);

export const deleteAttachmentType = (payload: AttachmentTypeRemovePayload) =>
  postApi<void>('/systementity/attachmenttype/remove', payload);

export const queryCityRegions = (payload: { page: number; size: number }) =>
  getApi<EntityQueryResponse<CityRegionRecord>>(
    '/systementity/cityregion/query',
    { params: payload },
  );

export const getCityRegionDetail = (regionCode: string) =>
  getApi<CityRegionRecord>('/systementity/cityregion/detail', {
    params: { regionCode },
  });

export const createCityRegion = (payload: CityRegionSavePayload) =>
  postApi<void>('/systementity/cityregion/add', payload);

export const updateCityRegion = (payload: CityRegionSavePayload) =>
  postApi<void>('/systementity/cityregion/update', payload);

export const deleteCityRegion = (payload: CityRegionRemovePayload) =>
  postApi<void>('/systementity/cityregion/remove', payload);

export const queryFraudFlags = (payload: { page: number; size: number }) =>
  getApi<EntityQueryResponse<FraudFlagRecord>>(
    '/systementity/fraudflag/query',
    { params: payload },
  );

export const getFraudFlagDetail = (fraudId: string) =>
  getApi<FraudFlagRecord>('/systementity/fraudflag/detail', {
    params: { fraudId },
  });

export const createFraudFlag = (payload: FraudFlagSavePayload) =>
  postApi<void>('/systementity/fraudflag/add', payload);

export const updateFraudFlag = (payload: FraudFlagSavePayload) =>
  postApi<void>('/systementity/fraudflag/update', payload);

export const deleteFraudFlag = (payload: FraudFlagRemovePayload) =>
  postApi<void>('/systementity/fraudflag/remove', payload);

export const queryClientGroupCodes = (payload: { page: number; size: number }) =>
  getApi<EntityQueryResponse<ClientGroupCodeRecord>>(
    '/systementity/clientgroupcode/query',
    { params: payload },
  );

export const getClientGroupCodeDetail = (clientGroupId: string) =>
  getApi<ClientGroupCodeRecord>('/systementity/clientgroupcode/detail', {
    params: { clientGroupId },
  });

export const createClientGroupCode = (payload: ClientGroupCodeSavePayload) =>
  postApi<void>('/systementity/clientgroupcode/add', payload);

export const updateClientGroupCode = (payload: ClientGroupCodeSavePayload) =>
  postApi<void>('/systementity/clientgroupcode/update', payload);

export const deleteClientGroupCode = (payload: ClientGroupCodeRemovePayload) =>
  postApi<void>('/systementity/clientgroupcode/remove', payload);
