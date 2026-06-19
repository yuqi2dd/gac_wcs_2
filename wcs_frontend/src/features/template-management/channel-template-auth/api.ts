import { deleteApi, getApi, postApi } from '@/shared/http';
import type {
  ChannelTemplateAuthDetailResponse,
  ChannelTemplateAuthPreAddResponse,
  ChannelTemplateAuthPreUpdateResponse,
  ChannelTemplateAuthQueryResponse,
  ChannelTemplateAuthSaveRequest,
} from './types';

export const queryChannelTemplateAuths = (payload: {
  page: number;
  size: number;
}) =>
  getApi<ChannelTemplateAuthQueryResponse>(
    '/template-management/channel-template-auth/query',
    {
      params: {
        page: payload.page,
        size: payload.size,
      },
    },
  );

export const getChannelTemplateAuthPreAdd = () =>
  getApi<ChannelTemplateAuthPreAddResponse>(
    '/template-management/channel-template-auth/preadd',
  );

export const getChannelTemplateAuthPreUpdate = (id: string) =>
  getApi<ChannelTemplateAuthPreUpdateResponse>(
    '/template-management/channel-template-auth/preupdate',
    {
      params: { id },
    },
  );

export const getChannelTemplateAuthDetail = (id: string) =>
  getApi<ChannelTemplateAuthDetailResponse>(
    '/template-management/channel-template-auth/viewdetail',
    {
      params: { id },
    },
  );

export const createChannelTemplateAuth = (
  payload: ChannelTemplateAuthSaveRequest,
) =>
  postApi<void>('/template-management/channel-template-auth/add', payload);

export const updateChannelTemplateAuth = (
  payload: ChannelTemplateAuthSaveRequest,
) =>
  postApi<void>(
    '/template-management/channel-template-auth/update',
    payload,
  );

export const deleteChannelTemplateAuth = (id: string) =>
  deleteApi<void>(
    `/template-management/channel-template-auth/remove/${encodeURIComponent(id)}`,
  );
