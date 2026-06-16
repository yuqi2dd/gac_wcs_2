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
    '/wcs/systementity/attachmenttype/query',
    { params: payload },
  );

export const getAttachmentTypeDetail = (typId: string) =>
  getApi<AttachmentTypeRecord>('/wcs/systementity/attachmenttype/detail', {
    params: { typId },
  });

export const createAttachmentType = (payload: AttachmentTypeSavePayload) =>
  postApi<void>('/wcs/systementity/attachmenttype/add', payload);

export const updateAttachmentType = (payload: AttachmentTypeSavePayload) =>
  postApi<void>('/wcs/systementity/attachmenttype/update', payload);

export const deleteAttachmentType = (payload: AttachmentTypeRemovePayload) =>
  postApi<void>('/wcs/systementity/attachmenttype/remove', payload);

export const queryCityRegions = (payload: { page: number; size: number }) =>
  getApi<EntityQueryResponse<CityRegionRecord>>(
    '/wcs/systementity/cityregion/query',
    { params: payload },
  );

export const getCityRegionDetail = (regionCode: string) =>
  getApi<CityRegionRecord>('/wcs/systementity/cityregion/detail', {
    params: { regionCode },
  });

export const createCityRegion = (payload: CityRegionSavePayload) =>
  postApi<void>('/wcs/systementity/cityregion/add', payload);

export const updateCityRegion = (payload: CityRegionSavePayload) =>
  postApi<void>('/wcs/systementity/cityregion/update', payload);

export const deleteCityRegion = (payload: CityRegionRemovePayload) =>
  postApi<void>('/wcs/systementity/cityregion/remove', payload);

export const queryFraudFlags = (payload: { page: number; size: number }) =>
  getApi<EntityQueryResponse<FraudFlagRecord>>(
    '/wcs/systementity/fraudflag/query',
    { params: payload },
  );

export const getFraudFlagDetail = (fraudId: string) =>
  getApi<FraudFlagRecord>('/wcs/systementity/fraudflag/detail', {
    params: { fraudId },
  });

export const createFraudFlag = (payload: FraudFlagSavePayload) =>
  postApi<void>('/wcs/systementity/fraudflag/add', payload);

export const updateFraudFlag = (payload: FraudFlagSavePayload) =>
  postApi<void>('/wcs/systementity/fraudflag/update', payload);

export const deleteFraudFlag = (payload: FraudFlagRemovePayload) =>
  postApi<void>('/wcs/systementity/fraudflag/remove', payload);

export const queryClientGroupCodes = (payload: { page: number; size: number }) =>
  getApi<EntityQueryResponse<ClientGroupCodeRecord>>(
    '/wcs/systementity/clientgroupcode/query',
    { params: payload },
  );

export const getClientGroupCodeDetail = (clientGroupId: string) =>
  getApi<ClientGroupCodeRecord>('/wcs/systementity/clientgroupcode/detail', {
    params: { clientGroupId },
  });

export const createClientGroupCode = (payload: ClientGroupCodeSavePayload) =>
  postApi<void>('/wcs/systementity/clientgroupcode/add', payload);

export const updateClientGroupCode = (payload: ClientGroupCodeSavePayload) =>
  postApi<void>('/wcs/systementity/clientgroupcode/update', payload);

export const deleteClientGroupCode = (payload: ClientGroupCodeRemovePayload) =>
  postApi<void>('/wcs/systementity/clientgroupcode/remove', payload);
