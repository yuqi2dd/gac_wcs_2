import { getApi, postApi } from '@/shared/http';
import { saveBlob } from '@/utils/file';
import { request } from '@umijs/max';
import type {
  CaseExportExportRequest,
  CaseExportInitResponse,
  CaseExportQueryRequest,
  CaseExportQueryResponse,
} from './types';

const BASE = '/outsource/case-export';

type BlobDownloadResponse = {
  status: number;
  data: Blob;
  headers?: Record<string, string> | Headers;
};

/**
 * 从 Content-Disposition 解析下载文件名。
 */
const extractFileName = (
  headers: Record<string, string> | Headers | undefined,
  fallback: string,
) => {
  const contentDisposition =
    headers instanceof Headers
      ? headers.get('content-disposition')
      : String(headers?.['content-disposition'] ?? '');
  if (!contentDisposition) {
    return fallback;
  }
  const utf8Match = contentDisposition.match(/filename\*=UTF-8''([^;]+)/i);
  if (utf8Match?.[1]) {
    return decodeURIComponent(utf8Match[1]);
  }
  const basicMatch = contentDisposition.match(/filename="?([^";]+)"?/i);
  if (basicMatch?.[1]) {
    return decodeURIComponent(basicMatch[1]);
  }
  return fallback;
};

/**
 * 校验 blob 下载响应；失败时尽量解析后端 message。
 */
const assertBlobDownload = async (
  response: BlobDownloadResponse,
  fallbackMessage: string,
) => {
  if (response.status >= 200 && response.status < 300) {
    if (response.data instanceof Blob) {
      return response;
    }
    throw new Error(fallbackMessage);
  }

  let message = fallbackMessage;
  try {
    const payloadText = await response.data.text();
    const parsed = JSON.parse(payloadText) as { message?: string };
    message = parsed.message || message;
  } catch {
    // 非 JSON 错误时保留默认提示。
  }
  throw new Error(message);
};

/** 初始化下拉与当前用户岗位 */
export const initCaseExport = () => getApi<CaseExportInitResponse>(`${BASE}/init`);

/** 分页查询可导出外包案件 */
export const queryCaseExport = (payload: CaseExportQueryRequest) =>
  postApi<CaseExportQueryResponse>(`${BASE}/query`, payload);

/** 导出 Excel 并触发浏览器下载 */
export const exportCaseExport = async (payload: CaseExportExportRequest) => {
  const response = (await request<Blob>(`${BASE}/export`, {
    method: 'POST',
    data: payload,
    responseType: 'blob',
    getResponse: true,
    skipErrorHandler: true,
  })) as BlobDownloadResponse;

  const validResponse = await assertBlobDownload(response, '导出失败');
  const fileName = extractFileName(validResponse.headers, 'case_export.xls');
  saveBlob(validResponse.data, fileName);
};
