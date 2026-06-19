import { request } from '@umijs/max';
import { getApi } from '@/shared/http';
import type {
  DdPaymentExportResponse,
  DdPaymentFilter,
  DdPaymentTabDto,
} from './types';

export const getDdPaymentTab = (
  caseId: string,
  deductionResult: DdPaymentFilter,
  taskId?: string,
  taskCategoryId?: string,
) =>
  getApi<DdPaymentTabDto>('/wcs/case-manager/collection-tasks/tabs/dd-payment', {
    params: {
      caseId,
      deductionResult,
      ...(taskId ? { taskId } : {}),
      ...(taskCategoryId ? { taskCategoryId } : {}),
    },
  });

export const exportDdPaymentTab = async (
  caseId: string,
  deductionResult: DdPaymentFilter,
  taskId?: string,
  taskCategoryId?: string,
): Promise<DdPaymentExportResponse> => {
  const response = await request<Blob>(
    '/wcs/case-manager/collection-tasks/tabs/dd-payment/export',
    {
      method: 'GET',
      params: {
        caseId,
        deductionResult,
        ...(taskId ? { taskId } : {}),
        ...(taskCategoryId ? { taskCategoryId } : {}),
      },
      responseType: 'blob',
      getResponse: true,
      skipErrorHandler: true,
    },
  );

  if (response.status < 200 || response.status >= 300) {
    let message = '导出失败';
    try {
      const payload = await response.data.text();
      const parsed = JSON.parse(payload) as { message?: string };
      message = parsed.message || message;
    } catch {
      // Ignore parse failures and use the fallback message.
    }
    throw new Error(message);
  }

  const contentDisposition = String(response.headers?.['content-disposition'] ?? '');
  const fileName = decodeFileName(contentDisposition) || 'dd-payment.xls';
  return {
    blob: response.data,
    fileName,
  };
};

const decodeFileName = (contentDisposition: string) => {
  const utf8Match = contentDisposition.match(/filename\*=UTF-8''([^;]+)/i);
  if (utf8Match?.[1]) {
    return decodeURIComponent(utf8Match[1]);
  }
  const plainMatch = contentDisposition.match(/filename="?([^"]+)"?/i);
  return plainMatch?.[1];
};
