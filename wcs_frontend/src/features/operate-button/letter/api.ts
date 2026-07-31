import { getApi, postApi } from '@/shared/http';
import { saveBlob } from '@/utils/file';
import { request } from '@umijs/max';
import type {
  CollectionLetterOptionsResponse,
  CollectionLetterRequest,
  CollectionLetterSendResponse,
} from './types';

/** 信函弹窗候选项 */
export const getCollectionTaskLetterOptions = (taskId: string) =>
  getApi<CollectionLetterOptionsResponse>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/letter-options`,
  );

/** 发送信函并生成 docx */
export const submitCollectionTaskLetter = (
  taskId: string,
  payload: CollectionLetterRequest,
) =>
  postApi<CollectionLetterSendResponse>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/letter`,
    payload,
  );

/** 下载已生成的信函文件 */
export const downloadCollectionTaskLetter = async (
  taskId: string,
  relativePath: string,
  fallbackFileName?: string,
) => {
  const response = await request<Blob>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/letter/download`,
    {
      method: 'GET',
      params: { file: relativePath },
      responseType: 'blob',
      getResponse: true,
      skipErrorHandler: true,
    },
  );

  if (response.status < 200 || response.status >= 300) {
    let message = '信函下载失败';
    try {
      const payload = await response.data.text();
      const parsed = JSON.parse(payload) as { message?: string };
      message = parsed.message || message;
    } catch {
      // ignore
    }
    throw new Error(message);
  }

  const contentDisposition = String(response.headers?.['content-disposition'] ?? '');
  const utf8Match = contentDisposition.match(/filename\*=UTF-8''([^;]+)/i);
  const plainMatch = contentDisposition.match(/filename="?([^"]+)"?/i);
  const fileName = utf8Match?.[1]
    ? decodeURIComponent(utf8Match[1])
    : plainMatch?.[1] || fallbackFileName || 'letter.docx';
  saveBlob(response.data, fileName);
};
