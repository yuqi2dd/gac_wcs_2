import { request } from '@umijs/max';

export const saveBlob = (blob: Blob, fileName: string) => {
  const url = window.URL.createObjectURL(blob);
  const anchor = document.createElement('a');
  anchor.href = url;
  anchor.download = fileName;
  document.body.appendChild(anchor);
  anchor.click();
  anchor.remove();
  window.URL.revokeObjectURL(url);
};

type HeaderLike =
  | Headers
  | Record<string, string | undefined>
  | { get?: (name: string) => string | null }
  | undefined;

/** 从 Content-Disposition 解析下载文件名 */
export const parseContentDisposition = (
  headers: HeaderLike,
  fallback = 'download.bin',
) => {
  let disposition = '';
  if (!headers) {
    return fallback;
  }
  if (typeof (headers as Headers).get === 'function') {
    disposition =
      (headers as Headers).get('content-disposition') ??
      (headers as Headers).get('Content-Disposition') ??
      '';
  } else {
    const record = headers as Record<string, string | undefined>;
    disposition =
      record['content-disposition'] ||
      record['Content-Disposition'] ||
      '';
  }

  const matched = /filename\*?=(?:UTF-8''|")?([^";]+)/i.exec(disposition);
  if (!matched) {
    return fallback;
  }
  try {
    return decodeURIComponent(matched[1].replace(/"/g, ''));
  } catch {
    return matched[1].replace(/"/g, '') || fallback;
  }
};

type BlobDownloadResponse = {
  data: Blob;
  headers?: Record<string, string | undefined>;
};

/**
 * 统一 blob 下载：POST/GET + getResponse + Content-Disposition + saveBlob。
 * 新导出接口优先使用本方法，避免在各 api.ts 复制样板。
 */
export const downloadBlob = async (
  url: string,
  options?: {
    method?: 'GET' | 'POST';
    data?: unknown;
    params?: Record<string, unknown>;
    fileName?: string;
  },
) => {
  const method = options?.method ?? 'POST';
  const response = (await request<Blob>(url, {
    method,
    data: options?.data,
    params: options?.params,
    responseType: 'blob',
    getResponse: true,
  })) as BlobDownloadResponse;

  const fileName = parseContentDisposition(
    response.headers,
    options?.fileName ?? 'download.bin',
  );
  saveBlob(response.data, fileName);
  return fileName;
};
