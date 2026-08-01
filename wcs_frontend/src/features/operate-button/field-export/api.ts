import { getApi, postApi } from '@/shared/http';
import { saveBlob } from '@/utils/file';
import { request } from '@umijs/max';
import type {
  CollectionFieldExportOptionsResponse,
  CollectionFieldExportRequest,
  CollectionFieldExportSubmitResponse,
} from './types';

/** 实地文书导出弹窗候选项 */
export const getCollectionTaskFieldExportOptions = (taskId: string) =>
  getApi<CollectionFieldExportOptionsResponse>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/field-export-options`,
  );

/** 生成实地文书 */
export const submitCollectionTaskFieldExport = (
  taskId: string,
  payload: CollectionFieldExportRequest,
) =>
  postApi<CollectionFieldExportSubmitResponse>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/field-export`,
    payload,
  );

/** 下载已生成的实地文书 */
export const downloadCollectionTaskFieldExport = async (
  taskId: string,
  relativePath: string,
  fallbackFileName?: string,
) => {
  const response = await request<Blob>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/field-export/download`,
    {
      method: 'GET',
      params: { file: relativePath },
      responseType: 'blob',
      getResponse: true,
      skipErrorHandler: true,
    },
  );

  if (response.status < 200 || response.status >= 300) {
    let message = '实地文书下载失败';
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
    : plainMatch?.[1] || fallbackFileName || 'field_export.docx';
  saveBlob(response.data, fileName);
};
