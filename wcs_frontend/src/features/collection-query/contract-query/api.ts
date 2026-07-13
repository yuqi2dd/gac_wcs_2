import { getApi, postApi } from '@/shared/http';
import { saveBlob } from '@/utils/file';
import { request } from '@umijs/max';
import type {
  BatchDesensitizationResponse,
  ContractDetailResponse,
  ContractQueryOptionsResponse,
  ContractQueryRequest,
  ContractQueryResponse,
} from './types';

/** 查询合同列表。 */
export const queryContracts = (payload: ContractQueryRequest) =>
  postApi<ContractQueryResponse>('/collection-query/contracts/query', payload);

/** 查询合同查询页下拉项。 */
export const getContractQueryOptions = () =>
  getApi<ContractQueryOptionsResponse>('/collection-query/contracts/options');

/** 导出当前筛选命中的合同列表。 */
export const exportContracts = async (payload: ContractQueryRequest) => {
  const response = await request<Blob>('/collection-query/contracts/export', {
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
      // 非 JSON 错误沿用默认提示。
    }
    throw new Error(message);
  }

  saveBlob(response.data, 'contract-query.csv');
};

/** 批量提交合同脱敏申请。 */
export const batchApplyContractDesensitization = (contractNos: string[]) =>
  postApi<BatchDesensitizationResponse>('/desensitization/auth/batch-apply', {
    contractNos,
  });

/** 查询合同详情。 */
export const getContractDetail = (contractId: string) =>
  getApi<ContractDetailResponse>(
    `/collection-query/contracts/detail/${encodeURIComponent(contractId)}`,
  );
