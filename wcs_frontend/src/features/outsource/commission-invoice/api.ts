import { deleteApi, getApi } from '@/shared/http';
import { saveBlob } from '@/utils/file';
import { request } from '@umijs/max';
import type {
  CommissionInvoicePreAddResponse,
  CommissionInvoiceQueryParams,
  CommissionInvoiceQueryResponse,
} from './types';

const BASE = '/outsource/commission-invoice';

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

/** 分页查询佣金发票 */
export const queryCommissionInvoices = (payload: CommissionInvoiceQueryParams) =>
  getApi<CommissionInvoiceQueryResponse>(`${BASE}/query`, {
    params: payload,
  });

/** 新增页外包公司下拉 */
export const getCommissionInvoicePreAdd = () =>
  getApi<CommissionInvoicePreAddResponse>(`${BASE}/preadd`);

/**
 * 新增佣金发票并上传附件（multipart）。
 * 使用原始 FormData，由浏览器自动带 boundary。
 */
export const addCommissionInvoice = async (payload: {
  companyId: string;
  settlementAmt: number;
  settlementMonth: string;
  file: File;
}) => {
  const formData = new FormData();
  formData.append('companyId', payload.companyId);
  formData.append('settlementAmt', String(payload.settlementAmt));
  formData.append('settlementMonth', payload.settlementMonth);
  formData.append('file', payload.file);

  try {
    const response = await request<ApiBody<void>>(`${BASE}/add`, {
      method: 'POST',
      data: formData,
      headers: {},
      skipErrorHandler: true,
    });
    if (!response.success || response.code !== 200) {
      throw new Error(response.message || '上传失败');
    }
  } catch (error) {
    throw new Error(extractErrorMessage(error, '上传失败'));
  }
};

/** 下载发票附件并触发浏览器保存 */
export const downloadCommissionInvoice = async (
  seq: string,
  fallbackFileName?: string,
) => {
  const response = await request<Blob>(
    `${BASE}/${encodeURIComponent(seq)}/download`,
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
      // ignore parse failure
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
    : plainMatch?.[1] || fallbackFileName || 'attachment';
  saveBlob(response.data, fileName);
};

/** 删除佣金发票及附件 */
export const deleteCommissionInvoice = (seq: string) =>
  deleteApi<void>(`${BASE}/${encodeURIComponent(seq)}`);
