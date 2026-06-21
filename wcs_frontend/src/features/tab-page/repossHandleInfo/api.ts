import { request } from '@umijs/max';
import { deleteApi, getApi, postApi, putApi } from '@/shared/http';
import type {
  AttachmentRow,
  BuyerPriceRow,
  EstimateRow,
  RepossEntryForm,
  RepossHandleInfoTabDto,
  RepossProcessForm,
  RepossPutForm,
  SaveBuyerPriceRequest,
  SaveEstimateRequest,
  SaveMemoRequest,
} from './types';

const BASE_URL = '/case-manager/tabs/reposs-handle-info';

export const getRepossHandleInfoTab = (caseId: string, positionId?: string) =>
  getApi<RepossHandleInfoTabDto>(BASE_URL, {
    params: {
      caseId,
      ...(positionId ? { positionId } : {}),
    },
  });

export const saveRepossEntry = (payload: RepossEntryForm) =>
  putApi<RepossEntryForm>(`${BASE_URL}/reposs-entry`, payload);

export const saveRepossProcess = (payload: RepossProcessForm) =>
  putApi<RepossProcessForm>(`${BASE_URL}/reposs-process`, payload);

export const saveRepossPut = (payload: RepossPutForm) =>
  putApi<RepossPutForm>(`${BASE_URL}/reposs-put`, payload);

export const createEstimate = (payload: SaveEstimateRequest) =>
  postApi<EstimateRow>(`${BASE_URL}/estimates`, payload);

export const updateEstimate = (estimateId: string, payload: SaveEstimateRequest) =>
  putApi<EstimateRow>(`${BASE_URL}/estimates/${estimateId}`, payload);

export const deleteEstimate = (estimateId: string) =>
  deleteApi<void>(`${BASE_URL}/estimates/${estimateId}`);

export const createBuyerPrice = (payload: SaveBuyerPriceRequest) =>
  postApi<BuyerPriceRow>(`${BASE_URL}/buyer-prices`, payload);

export const updateBuyerPrice = (buyerPriceId: string, payload: SaveBuyerPriceRequest) =>
  putApi<BuyerPriceRow>(`${BASE_URL}/buyer-prices/${buyerPriceId}`, payload);

export const deleteBuyerPrice = (buyerPriceId: string) =>
  deleteApi<void>(`${BASE_URL}/buyer-prices/${buyerPriceId}`);

export const createMemo = (payload: SaveMemoRequest) =>
  postApi(`${BASE_URL}/memos`, payload);

export const uploadAttachment = async (
  caseId: string,
  atmtType: string,
  file: File,
  realName?: string,
) => {
  const formData = new FormData();
  formData.append('caseId', caseId);
  formData.append('atmtType', atmtType);
  if (realName) {
    formData.append('realName', realName);
  }
  formData.append('file', file);

  // Keep the raw FormData body so the browser can generate the multipart boundary.
  const response = await request<{ success: boolean; code: number; message: string; data: AttachmentRow }>(
    `${BASE_URL}/attachments`,
    {
      method: 'POST',
      data: formData,
      headers: {},
    },
  );

  if (!response.success || response.code !== 200) {
    throw new Error(response.message || '附件上传失败');
  }
  return response.data;
};

export const downloadAttachment = async (attachmentId: string) => {
  const response = await request<Blob>(`${BASE_URL}/attachments/${attachmentId}/download`, {
    method: 'GET',
    responseType: 'blob',
    getResponse: true,
    skipErrorHandler: true,
  });

  if (response.status < 200 || response.status >= 300) {
    throw new Error('附件下载失败');
  }

  const contentDisposition = String(response.headers?.['content-disposition'] ?? '');
  const utf8Match = contentDisposition.match(/filename\*=UTF-8''([^;]+)/i);
  const plainMatch = contentDisposition.match(/filename=\"?([^\"]+)\"?/i);
  const fileName = utf8Match?.[1]
    ? decodeURIComponent(utf8Match[1])
    : plainMatch?.[1] || 'attachment';

  return {
    blob: response.data,
    fileName,
  };
};

export const deleteAttachment = (attachmentId: string) =>
  deleteApi<void>(`${BASE_URL}/attachments/${attachmentId}`);
