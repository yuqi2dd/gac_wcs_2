import type { CollectionActionImportResult } from '@/features/outsource/collection-action-import/types';
import { saveBlob } from '@/utils/file';
import { request } from '@umijs/max';

/**
 * 下载外部催收行动导入 Excel 模板。
 */
export const downloadCollectionActionImportTemplate = async () => {
  const response = await request<Blob>('/outsource/collection-action-import/template', {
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
      // 非 JSON 错误体时保留默认文案
    }
    throw new Error(message);
  }

  const contentDisposition = String(response.headers?.['content-disposition'] ?? '');
  const utf8Match = contentDisposition.match(/filename\*=UTF-8''([^;]+)/i);
  const plainMatch = contentDisposition.match(/filename="?([^"]+)"?/i);
  const fileName = utf8Match?.[1]
    ? decodeURIComponent(utf8Match[1])
    : plainMatch?.[1] || 'outsourcingCollectionReport.xls';
  saveBlob(response.data, fileName);
};

/**
 * 上传并导入外部催收行动 Excel。
 *
 * @param file 用户选择的 xls/xlsx
 */
export const importCollectionAction = async (file: File): Promise<CollectionActionImportResult> => {
  const formData = new FormData();
  formData.append('file', file);

  const response = await request<{
    success: boolean;
    code: number;
    message: string;
    data: CollectionActionImportResult;
  }>('/outsource/collection-action-import/import', {
    method: 'POST',
    data: formData,
    headers: {},
  });

  if (!response.success || response.code !== 200) {
    throw new Error(response.message || '导入失败');
  }
  return response.data;
};
