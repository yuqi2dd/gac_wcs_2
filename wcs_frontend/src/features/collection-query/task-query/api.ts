import { getApi, postApi } from '@/shared/http';
import { saveBlob } from '@/utils/file';
import { request } from '@umijs/max';
import type {
  TaskCustomerExportRequest,
  TaskParallelOptionsResponse,
  TaskParallelRequest,
  TaskParallelResponse,
  TaskQueryOptionsResponse,
  TaskQueryRequest,
  TaskQueryResponse,
} from './types';

type BlobDownloadResponse = {
  status: number;
  data: Blob;
  headers?: Record<string, string> | Headers;
};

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

export const queryTasks = (payload: TaskQueryRequest) =>
  postApi<TaskQueryResponse>('/collection-query/tasks/query', payload);

export const getTaskQueryOptions = () =>
  getApi<TaskQueryOptionsResponse>('/collection-query/tasks/options');

export const exportTasks = async (payload: TaskQueryRequest) => {
  const response = (await request<Blob>('/collection-query/tasks/export', {
    method: 'POST',
    data: payload,
    responseType: 'blob',
    getResponse: true,
    skipErrorHandler: true,
  })) as BlobDownloadResponse;

  const validResponse = await assertBlobDownload(response, '导出失败');
  saveBlob(validResponse.data, 'collection-task-query.csv');
};

export const exportTaskCustomerInfo = async (payload: TaskCustomerExportRequest) => {
  const response = (await request<Blob>('/collection-query/tasks/customer-export', {
    method: 'POST',
    data: payload,
    responseType: 'blob',
    getResponse: true,
    skipErrorHandler: true,
  })) as BlobDownloadResponse;

  const validResponse = await assertBlobDownload(response, '客户资料导出失败');
  const fileName = extractFileName(
    validResponse.headers,
    payload.contractNos.length <= 1 ? 'customer-info.docx' : 'customer-info.zip',
  );
  saveBlob(validResponse.data, fileName);
};

export const getTaskParallelOptions = (
  stage?: string,
  targetTaskCategoryId?: string,
  targetPositionId?: string,
) =>
  getApi<TaskParallelOptionsResponse>('/collection-query/tasks/parallel-options', {
    params: {
      ...(stage ? { stage } : {}),
      ...(targetTaskCategoryId ? { targetTaskCategoryId } : {}),
      ...(targetPositionId ? { targetPositionId } : {}),
    },
  });

export const submitTaskParallel = (payload: TaskParallelRequest) =>
  postApi<TaskParallelResponse>('/collection-query/tasks/parallel', payload);
