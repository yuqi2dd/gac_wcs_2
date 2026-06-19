import { getApi, postApi } from '@/shared/http';
import type {
  AgentRateDeleteRequest,
  AgentRatePreAddResponse,
  AgentRateQueryResponse,
  AgentRateSaveRequest,
  AgentRateViewResponse,
} from './types';

export const queryAgentRates = (payload: { page: number; size: number }) =>
  getApi<AgentRateQueryResponse>('/agentrate/query', {
    params: payload,
  });

export const getAgentRateView = (agentId: string) =>
  getApi<AgentRateViewResponse>('/agentrate/view', {
    params: { agentId },
  });

export const getAgentRatePreAdd = () =>
  getApi<AgentRatePreAddResponse>('/agentrate/preadd');

export const createAgentRate = (payload: AgentRateSaveRequest) =>
  postApi<void>('/agentrate/add', payload);

export const updateAgentRate = (payload: AgentRateSaveRequest) =>
  postApi<void>('/agentrate/update', payload);

export const deleteAgentRate = (payload: AgentRateDeleteRequest) =>
  postApi<void>('/agentrate/delete', payload);
