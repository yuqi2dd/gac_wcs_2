import { deleteApi, getApi, postApi } from '@/shared/http';
import type {
  ManagedTemplatePreloadResponse,
  ManagedTemplateQueryResponse,
  ManagedTemplateRecord,
  ManagedTemplateSaveRequest,
} from './types';

export const queryManagedTemplates = (
  apiBasePath: string,
  payload: {
    contentTemplateId?: string;
    contentTemplateName?: string;
    page: number;
    size: number;
  },
) =>
  getApi<ManagedTemplateQueryResponse>(`${apiBasePath}/query`, {
    params: {
      contentTemplateId: payload.contentTemplateId,
      contentTemplateName: payload.contentTemplateName,
      page: payload.page,
      size: payload.size,
    },
  });

export const getManagedTemplatePreAdd = (apiBasePath: string) =>
  getApi<ManagedTemplatePreloadResponse>(`${apiBasePath}/preadd`);

export const getManagedTemplatePreUpdate = (apiBasePath: string, id: string) =>
  getApi<ManagedTemplatePreloadResponse>(`${apiBasePath}/preupdate`, {
    params: { id },
  });

export const getManagedTemplateDetail = (apiBasePath: string, id: string) =>
  getApi<ManagedTemplateRecord>(`${apiBasePath}/viewdetail`, {
    params: { id },
  });

export const createManagedTemplate = (
  apiBasePath: string,
  payload: ManagedTemplateSaveRequest,
) => postApi<void>(`${apiBasePath}/add`, payload);

export const updateManagedTemplate = (
  apiBasePath: string,
  payload: ManagedTemplateSaveRequest,
) => postApi<void>(`${apiBasePath}/update`, payload);

export const deleteManagedTemplate = (apiBasePath: string, id: string) =>
  deleteApi<void>(`${apiBasePath}/remove/${encodeURIComponent(id)}`);
