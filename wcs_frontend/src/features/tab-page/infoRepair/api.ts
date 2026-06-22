import { getApi, postApi, putApi } from '@/shared/http';
import type {
  AddressSavePayload,
  CarRemarkPayload,
  FeedbackSavePayload,
  InfoRepairAdminAreaRow,
  InfoRepairFeedbackDetail,
  InfoRepairRegionOption,
  InfoRepairTabDto,
  OutsocSavePayload,
  PhoneSavePayload,
  StatusSavePayload,
} from './types';

export const getInfoRepairTab = (caseId: string, contractNo?: string) =>
  getApi<InfoRepairTabDto>('/case-manager/tabs/info-repair/detail', {
    params: {
      caseId,
      ...(contractNo ? { contractNo } : {}),
    },
  });

export const saveInfoRepairCarRemark = (payload: CarRemarkPayload) =>
  putApi<InfoRepairTabDto>(
    '/case-manager/tabs/info-repair/car-remark',
    payload,
  );

export const createInfoRepairPhone = (payload: PhoneSavePayload) =>
  postApi<InfoRepairTabDto>('/case-manager/tabs/info-repair/phones', payload);

export const updateInfoRepairPhone = (id: string, payload: PhoneSavePayload) =>
  putApi<InfoRepairTabDto>(
    `/case-manager/tabs/info-repair/phones/${encodeURIComponent(id)}`,
    payload,
  );

export const createInfoRepairAddress = (payload: AddressSavePayload) =>
  postApi<InfoRepairTabDto>(
    '/case-manager/tabs/info-repair/addresses',
    payload,
  );

export const updateInfoRepairAddress = (
  id: string,
  payload: AddressSavePayload,
) =>
  putApi<InfoRepairTabDto>(
    `/case-manager/tabs/info-repair/addresses/${encodeURIComponent(id)}`,
    payload,
  );

export const createInfoRepairOutsoc = (payload: OutsocSavePayload) =>
  postApi<InfoRepairTabDto>('/case-manager/tabs/info-repair/outsocs', payload);

export const updateInfoRepairOutsoc = (
  id: string,
  payload: OutsocSavePayload,
) =>
  putApi<InfoRepairTabDto>(
    `/case-manager/tabs/info-repair/outsocs/${encodeURIComponent(id)}`,
    payload,
  );

export const getInfoRepairFeedback = (
  caseId: string,
  feedbackId: string,
  feedbackType: string,
) =>
  getApi<InfoRepairFeedbackDetail>('/case-manager/tabs/info-repair/feedback', {
    params: { caseId, feedbackId, feedbackType },
  });

export const saveInfoRepairFeedback = (payload: FeedbackSavePayload) =>
  postApi<InfoRepairFeedbackDetail>(
    '/case-manager/tabs/info-repair/feedback',
    payload,
  );

export const saveInfoRepairStatus = (payload: StatusSavePayload) =>
  putApi<InfoRepairTabDto>('/case-manager/tabs/info-repair/status', payload);

export const getInfoRepairProvinces = () =>
  getApi<InfoRepairRegionOption[]>(
    '/case-manager/tabs/info-repair/regions/provinces',
  );

export const getInfoRepairCities = (stateCde: string) =>
  getApi<InfoRepairRegionOption[]>(
    '/case-manager/tabs/info-repair/regions/cities',
    {
      params: { stateCde },
    },
  );

export const getInfoRepairTowns = (stateCde: string, cityCode: string) =>
  getApi<InfoRepairRegionOption[]>(
    '/case-manager/tabs/info-repair/regions/towns',
    {
      params: { stateCde, cityCode },
    },
  );

export const searchInfoRepairAdminArea = (params: {
  stateCde: string;
  cityCode: string;
  townName?: string;
  villageStreet?: string;
}) =>
  getApi<InfoRepairAdminAreaRow[]>(
    '/case-manager/tabs/info-repair/admin-area/search',
    {
      params,
    },
  );
