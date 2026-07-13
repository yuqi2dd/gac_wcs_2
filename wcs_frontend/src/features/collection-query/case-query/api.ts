import { getApi, postApi } from '@/shared/http';
import { saveBlob } from '@/utils/file';
import { request } from '@umijs/max';
import type {
  BatchDesensitizationResponse,
  CaseQueryOptionsResponse,
  CaseQueryRequest,
  CaseQueryResponse,
  CaseRestoreRequest,
  CaseRestoreResponse,
} from './types';

/** 查询催收案件列表，返回后端统一分页结构。 */
export const queryCollectionCases = (payload: CaseQueryRequest) =>
  postApi<CaseQueryResponse>('/collection-query/cases/query', payload);

/** 查询案件查询页下拉选项。 */
export const getCaseQueryOptions = () =>
  getApi<CaseQueryOptionsResponse>('/collection-query/cases/options');

/** 发起归档案件恢复请求。 */
export const restoreCollectionCase = (payload: CaseRestoreRequest) =>
  postApi<CaseRestoreResponse>('/collection-query/cases/restore', payload);

/** 批量提交脱敏查看申请。 */
export const batchApplyCaseDesensitization = (contractNos: string[]) =>
  postApi<BatchDesensitizationResponse>(
    '/desensitization/auth/batch-apply',
    { contractNos },
  );

/** 导出当前筛选条件命中的案件列表。 */
export const exportCollectionCases = async (payload: CaseQueryRequest) => {
  const response = await request<Blob>('/collection-query/cases/export', {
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

  saveBlob(response.data, 'collection-case-query.csv');
};
