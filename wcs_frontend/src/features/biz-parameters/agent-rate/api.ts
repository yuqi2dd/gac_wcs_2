import { getApi, postApi } from '@/shared/http';
import type {
  AgentRateDeleteRequest,
  AgentRatePreAddResponse,
  AgentRateQueryResponse,
  AgentRateSaveRequest,
  AgentRateViewResponse,
} from './types';

export const queryAgentRates = (payload: { page: number; size: number }) =>
  getApi<AgentRateQueryResponse>('/wcs/agentrate/query', {
    params: payload,
  });

export const getAgentRateView = (agentId: string) =>
  getApi<AgentRateViewResponse>('/wcs/agentrate/view', {
    params: { agentId },
  });

export const getAgentRatePreAdd = () =>
  getApi<AgentRatePreAddResponse>('/wcs/agentrate/preadd');

export const createAgentRate = (payload: AgentRateSaveRequest) =>
  postApi<void>('/wcs/agentrate/add', payload);

export const updateAgentRate = (payload: AgentRateSaveRequest) =>
  postApi<void>('/wcs/agentrate/update', payload);

export const deleteAgentRate = (payload: AgentRateDeleteRequest) =>
  postApi<void>('/wcs/agentrate/delete', payload);
