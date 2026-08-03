import { getApi, postApi } from '@/shared/http';
import type {
  AgentCommissionInfoOptionsResponse,
  AgentCommissionInfoQueryRequest,
  AgentCommissionInfoQueryResponse,
} from './types';

/**
 * 查询页外包公司下拉。
 */
export const getAgentCommissionInfoOptions = () =>
  getApi<AgentCommissionInfoOptionsResponse>('/agent-commission-info/options');

/**
 * 分页查询外包佣金列表。
 *
 * @param payload 页码、页大小及可选过滤条件
 */
export const queryAgentCommissionInfo = (payload: AgentCommissionInfoQueryRequest) =>
  postApi<AgentCommissionInfoQueryResponse>('/agent-commission-info/query', payload);
