import { request } from '@umijs/max';
import { getApi, postApi } from '@/shared/http';
import { saveBlob } from '@/utils/file';
import type {
  CommissionRateDeleteRequest,
  CommissionRateImportResult,
  CommissionRatePreAddResponse,
  CommissionRateQueryResponse,
  CommissionRateSaveRequest,
  CommissionRateViewResponse,
} from './types';

const BASE = '/outsource/commission-rate';

/**
 * 分页查询佣金计算基数。
 */
export const queryCommissionRates = (payload: {
  agentId?: string;
  placType?: string;
  page: number;
  size: number;
}) =>
  getApi<CommissionRateQueryResponse>(`${BASE}/query`, {
    params: payload,
  });

/**
 * 查询单条详情。
 */
export const getCommissionRateView = (id: string) =>
  getApi<CommissionRateViewResponse>(`${BASE}/view`, {
    params: { id },
  });

/**
 * 加载新增/编辑下拉数据。
 */
export const getCommissionRatePreAdd = () =>
  getApi<CommissionRatePreAddResponse>(`${BASE}/preadd`);

/**
 * 新增佣金计算基数。
 */
export const createCommissionRate = (payload: CommissionRateSaveRequest) =>
  postApi<void>(`${BASE}/add`, payload);

/**
 * 更新佣金计算基数。
 */
export const updateCommissionRate = (payload: CommissionRateSaveRequest) =>
  postApi<void>(`${BASE}/update`, payload);

/**
 * 删除佣金计算基数。
 */
export const deleteCommissionRate = (payload: CommissionRateDeleteRequest) =>
  postApi<void>(`${BASE}/delete`, payload);

/**
 * 下载当前全量 Excel（兼作导入模板）。
 */
export const downloadCommissionRateTemplate = async () => {
  const response = await request<Blob>(`${BASE}/template`, {
    method: 'GET',
    responseType: 'blob',
    getResponse: true,
    skipErrorHandler: true,
  });

  if (response.status < 200 || response.status >= 300) {
    let message = '模板下载失败';
    try {
      const payload = await response.data.text();
      const parsed = JSON.parse(payload) as { message?: string };
      message = parsed.message || message;
    } catch {
      // ignore parse error
    }
    throw new Error(message);
  }

  const contentDisposition = String(
    response.headers?.['content-disposition'] ?? '',
  );
  const utf8Match = contentDisposition.match(/filename\*=UTF-8''([^;]+)/i);
  const plainMatch = contentDisposition.match(/filename="?([^"]+)"?/i);
  const fileName = utf8Match?.[1]
    ? decodeURIComponent(utf8Match[1])
    : plainMatch?.[1] || 'CommissionRate.xls';
  saveBlob(response.data, fileName);
};

/**
 * 上传 Excel 并全量替换佣金计算基数。
 * 使用原始 FormData，由浏览器自动带 multipart boundary。
 */
export const importCommissionRates = async (
  file: File,
): Promise<CommissionRateImportResult> => {
  const formData = new FormData();
  formData.append('file', file);

  const response = await request<{
    success: boolean;
    code: number;
    message: string;
    data: CommissionRateImportResult;
  }>(`${BASE}/import`, {
    method: 'POST',
    data: formData,
    headers: {},
  });

  if (!response.success || response.code !== 200) {
    throw new Error(response.message || '导入失败');
  }
  return response.data;
};
