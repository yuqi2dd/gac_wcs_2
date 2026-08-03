import { request } from '@umijs/max';
import { deleteApi, getApi, postApi, putApi } from '@/shared/http';
import { saveBlob } from '@/utils/file';
import type {
  AgentInfoDto,
  AgentInfoOptionsResponse,
  AgentInfoQueryRequest,
  AgentInfoQueryResponse,
  AgentInfoSaveRequest,
  PositionCheckResponse,
} from './types';

type BlobDownloadResponse = {
  data: Blob;
  headers?: Record<string, string>;
};

/**
 * 分页查询外包公司列表。
 */
export const queryAgentInfos = (payload: AgentInfoQueryRequest) =>
  postApi<AgentInfoQueryResponse>('/outsource/agent-info/query', payload);

/**
 * 加载表单下拉；编辑时传 agentId 回填。
 */
export const getAgentInfoOptions = (agentId?: string) =>
  getApi<AgentInfoOptionsResponse>('/outsource/agent-info/options', {
    params: agentId ? { agentId } : undefined,
  });

/**
 * 查看详情。
 */
export const getAgentInfoDetail = (agentId: string) =>
  getApi<AgentInfoDto>(
    `/outsource/agent-info/detail/${encodeURIComponent(agentId)}`,
  );

/**
 * 校验外包岗位是否可用。
 */
export const checkAgentPosition = (positionId: string, agentId?: string) =>
  getApi<PositionCheckResponse>('/outsource/agent-info/check-position', {
    params: {
      positionId,
      ...(agentId ? { agentId } : {}),
    },
  });

/**
 * 新增外包公司。
 */
export const createAgentInfo = (payload: AgentInfoSaveRequest) =>
  postApi<void>('/outsource/agent-info/create', payload);

/**
 * 更新外包公司。
 */
export const updateAgentInfo = (agentId: string, payload: AgentInfoSaveRequest) =>
  putApi<void>(
    `/outsource/agent-info/update/${encodeURIComponent(agentId)}`,
    payload,
  );

/**
 * 删除外包公司。
 */
export const deleteAgentInfo = (agentId: string) =>
  deleteApi<void>(
    `/outsource/agent-info/delete/${encodeURIComponent(agentId)}`,
  );

/**
 * 按当前筛选条件导出 xls。
 */
export const exportAgentInfos = async (payload: AgentInfoQueryRequest) => {
  const response = (await request<Blob>('/outsource/agent-info/export', {
    method: 'POST',
    data: payload,
    responseType: 'blob',
    getResponse: true,
  })) as BlobDownloadResponse;

  const contentDisposition = String(
    response.headers?.['content-disposition'] ||
      response.headers?.['Content-Disposition'] ||
      '',
  );
  const utf8Match = contentDisposition.match(/filename\*=UTF-8''([^;]+)/i);
  const plainMatch = contentDisposition.match(/filename="?([^";]+)"?/i);
  const fileName = utf8Match?.[1]
    ? decodeURIComponent(utf8Match[1])
    : plainMatch?.[1] ||
      `agentList_${new Date().toISOString().slice(0, 10)}.xls`;
  saveBlob(response.data, fileName);
};
