/**
 * 催收员坐席映射 HTTP 调用。
 */
import { getApi, postApi } from '@/shared/http';
import type {
  UserAgentDto,
  UserAgentPreAddResponse,
  UserAgentPreUpdateResponse,
  UserAgentQueryFilters,
  UserAgentQueryResponse,
  UserAgentSaveRequest,
} from './types';

export const normalizeUserAgentPayload = (
  payload: UserAgentSaveRequest,
): UserAgentSaveRequest => ({
  seq: payload.seq,
  userId: payload.userId.trim(),
  agentId: payload.agentId.trim(),
  phoneNum: payload.phoneNum.trim(),
});

export const queryUserAgents = (payload: {
  page: number;
  size: number;
  filters?: UserAgentQueryFilters;
}) =>
  getApi<UserAgentQueryResponse>('/user-agent/query', {
    params: {
      page: payload.page,
      size: payload.size,
      ...(payload.filters ?? {}),
    },
  });

export const getUserAgentPreAdd = () =>
  getApi<UserAgentPreAddResponse>('/user-agent/preadd');

export const createUserAgent = (payload: UserAgentSaveRequest) =>
  postApi<void>('/user-agent/add', normalizeUserAgentPayload(payload));

export const getUserAgentPreUpdate = (seq: number) =>
  getApi<UserAgentPreUpdateResponse>('/user-agent/preupdate', {
    params: { seq },
  });

export const updateUserAgent = (payload: UserAgentSaveRequest) =>
  postApi<void>('/user-agent/update', normalizeUserAgentPayload(payload));

export const getUserAgentDetail = (seq: number) =>
  getApi<UserAgentDto>('/user-agent/viewdetail', {
    params: { seq },
  });

export const removeUserAgent = (seq: number) =>
  postApi<void>('/user-agent/remove', { seq });
