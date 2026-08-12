import { getApi, postApi } from '@/shared/http';
import { saveBlob } from '@/utils/file';
import { request } from '@umijs/max';
import type {
  AgentCaseQueryOptionsResponse,
  AgentCaseQueryRequest,
  AgentCaseQueryResponse,
} from './types';

/** 查询外包案件列表，返回后端统一分页结构。 */
export const queryAgentCases = (payload: AgentCaseQueryRequest) =>
  postApi<AgentCaseQueryResponse>('/collection-query/agent-cases/query', payload);

/** 查询外包查询页下拉选项。 */
export const getAgentCaseQueryOptions = () =>
  getApi<AgentCaseQueryOptionsResponse>('/collection-query/agent-cases/options');

/** 导出当前筛选条件命中的外包案件列表。 */
export const exportAgentCases = async (payload: AgentCaseQueryRequest) => {
  const response = await request<Blob>('/collection-query/agent-cases/export', {
    method: 'POST',
    data: payload,
    responseType: 'blob',
    getResponse: true,
    skipErrorHandler: true,
  });

  if (response.status < 200 || response.status >= 300) {
    let message = '导出失败';
    try {
      const payloadText = await response.data.text();
      const parsed = JSON.parse(payloadText) as { message?: string };
      message = parsed.message || message;
    } catch {
      // 后端返回非 JSON 错误时保留默认提示。
    }
    throw new Error(message);
  }

  saveBlob(response.data, 'agent-case-query.csv');
};
