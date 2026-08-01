import { deleteApi, getApi } from '@/shared/http';
import { saveBlob } from '@/utils/file';
import { request } from '@umijs/max';
import type {
  CollectionAttachOptionsResponse,
  CollectionAttachmentRow,
} from './types';

const basePath = (taskId: string) =>
  `/case-manager/collection-tasks/${encodeURIComponent(taskId)}`;

type ApiBody<T> = {
  success: boolean;
  code: number;
  message: string;
  data: T;
};

/** 从 umi 抛错中取出后端 ApiResponse.message */
const extractErrorMessage = (error: unknown, fallback: string) => {
  const responseData = (
    error as { response?: { data?: { message?: string } } } | undefined
  )?.response?.data;
  if (responseData?.message) {
    return responseData.message;
  }
  if (error instanceof Error && error.message) {
    return error.message;
  }
  return fallback;
};

/** 附件弹窗候选项与列表 */
export const getCollectionTaskAttachOptions = (taskId: string) =>
  getApi<CollectionAttachOptionsResponse>(`${basePath(taskId)}/attach-options`);

/** 上传附件（multipart）；skipErrorHandler 避免全局仅提示 HTTP 400 */
export const uploadCollectionTaskAttachment = async (
  taskId: string,
  atmtType: string,
  file: File,
  realName?: string,
) => {
  const formData = new FormData();
  formData.append('atmtType', atmtType);
  if (realName) {
    formData.append('realName', realName);
  }
  formData.append('file', file);

  try {
    const response = await request<ApiBody<CollectionAttachmentRow>>(
      `${basePath(taskId)}/attachments`,
      {
        method: 'POST',
        data: formData,
        headers: {},
        skipErrorHandler: true,
      },
    );

    if (!response.success || response.code !== 200) {
      throw new Error(response.message || '附件上传失败');
    }
    return response.data;
  } catch (error) {
    throw new Error(extractErrorMessage(error, '附件上传失败'));
  }
};

/** 下载附件并触发浏览器保存 */
export const downloadCollectionTaskAttachment = async (
  taskId: string,
  atmtId: string,
  fallbackFileName?: string,
) => {
  const response = await request<Blob>(
    `${basePath(taskId)}/attachments/${encodeURIComponent(atmtId)}/download`,
    {
      method: 'GET',
      responseType: 'blob',
      getResponse: true,
      skipErrorHandler: true,
    },
  );

  if (response.status < 200 || response.status >= 300) {
    let message = '附件下载失败';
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
    : plainMatch?.[1] || fallbackFileName || 'attachment';
  saveBlob(response.data, fileName);
};

/** 删除附件 */
export const deleteCollectionTaskAttachment = (taskId: string, atmtId: string) =>
  deleteApi<void>(
    `${basePath(taskId)}/attachments/${encodeURIComponent(atmtId)}`,
  );
