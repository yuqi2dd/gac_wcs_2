import { deleteApi, getApi, postApi } from '@/shared/http';
import type {
  OutboundPhoneCategoryMappingAddRequest,
  OutboundPhoneCategoryMappingPreAddResponse,
  OutboundPhoneCategoryMappingRow,
  OutboundPhoneCheckResponse,
  OutboundPhonePreAddResponse,
  OutboundPhonePreUpdateResponse,
  OutboundPhoneQueryFilters,
  OutboundPhoneQueryResponse,
  OutboundPhoneRecord,
  OutboundPhoneSaveRequest,
} from './types';

export const queryOutboundPhones = (payload: {
  page: number;
  size: number;
  filters?: OutboundPhoneQueryFilters;
}) =>
  getApi<OutboundPhoneQueryResponse>('/wcs/bizparameters/outbound-phone/query', {
    params: {
      page: payload.page,
      size: payload.size,
      ...(payload.filters ?? {}),
    },
  });

export const getOutboundPhonePreAdd = () =>
  getApi<OutboundPhonePreAddResponse>('/wcs/bizparameters/outbound-phone/preadd');

export const createOutboundPhone = (payload: OutboundPhoneSaveRequest) =>
  postApi<void>('/wcs/bizparameters/outbound-phone/add', payload);

export const getOutboundPhonePreUpdate = (sapId: string) =>
  getApi<OutboundPhonePreUpdateResponse>(
    '/wcs/bizparameters/outbound-phone/preupdate',
    {
      params: { sapId },
    },
  );

export const updateOutboundPhone = (payload: OutboundPhoneSaveRequest) =>
  postApi<void>('/wcs/bizparameters/outbound-phone/update', payload);

export const getOutboundPhoneDetail = (sapId: string) =>
  getApi<OutboundPhoneRecord>('/wcs/bizparameters/outbound-phone/viewdetail', {
    params: { sapId },
  });

export const deleteOutboundPhone = (sapId: string) =>
  deleteApi<void>(
    `/wcs/bizparameters/outbound-phone/remove/${encodeURIComponent(sapId)}`,
  );

export const checkOutboundPhoneNo = (
  phoneNo: string,
  excludeSapId?: string,
) =>
  getApi<OutboundPhoneCheckResponse>(
    '/wcs/bizparameters/outbound-phone/check-phone-no',
    {
      params: {
        phoneNo,
        excludeSapId,
      },
    },
  );

export const queryOutboundPhoneMappings = () =>
  getApi<OutboundPhoneCategoryMappingRow[]>(
    '/wcs/bizparameters/outbound-phone/category-mapping/query',
  );

export const getOutboundPhoneMappingPreAdd = () =>
  getApi<OutboundPhoneCategoryMappingPreAddResponse>(
    '/wcs/bizparameters/outbound-phone/category-mapping/preadd',
  );

export const addOutboundPhoneMapping = (
  payload: OutboundPhoneCategoryMappingAddRequest,
) =>
  postApi<void>(
    '/wcs/bizparameters/outbound-phone/category-mapping/add',
    payload,
  );

export const deleteOutboundPhoneMapping = (id: string) =>
  deleteApi<void>(
    `/wcs/bizparameters/outbound-phone/category-mapping/remove/${encodeURIComponent(id)}`,
  );

