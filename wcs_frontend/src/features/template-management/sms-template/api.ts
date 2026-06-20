import { deleteApi, getApi, postApi } from '@/shared/http';
import type {
  SmsTemplatePreloadResponse,
  SmsTemplateQueryResponse,
  SmsTemplateRecord,
  SmsTemplateSaveRequest,
} from './types';

export const querySmsTemplates = (payload: {
  contentTemplateId?: string;
  contentTemplateName?: string;
  page: number;
  size: number;
}) =>
  getApi<SmsTemplateQueryResponse>('/template-management/sms-template/query', {
    params: {
      contentTemplateId: payload.contentTemplateId,
      contentTemplateName: payload.contentTemplateName,
      page: payload.page,
      size: payload.size,
    },
  });

export const getSmsTemplatePreAdd = () =>
  getApi<SmsTemplatePreloadResponse>('/template-management/sms-template/preadd');

export const getSmsTemplatePreUpdate = (id: string) =>
  getApi<SmsTemplatePreloadResponse>(
    '/template-management/sms-template/preupdate',
    {
      params: { id },
    },
  );

export const getSmsTemplateDetail = (id: string) =>
  getApi<SmsTemplateRecord>('/template-management/sms-template/viewdetail', {
    params: { id },
  });

export const createSmsTemplate = (payload: SmsTemplateSaveRequest) =>
  postApi<void>('/template-management/sms-template/add', payload);

export const updateSmsTemplate = (payload: SmsTemplateSaveRequest) =>
  postApi<void>('/template-management/sms-template/update', payload);

export const deleteSmsTemplate = (id: string) =>
  deleteApi<void>(
    `/template-management/sms-template/remove/${encodeURIComponent(id)}`,
  );
