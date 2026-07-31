import { getApi, postApi } from '@/shared/http';
import type { CollectionSmsOptionsResponse, CollectionSmsRequest } from './types';

/** 短信弹窗候选项与预览正文（换模板/换人时重拉） */
export const getCollectionTaskSmsOptions = (
  taskId: string,
  templateId?: string,
  receiverKey?: string,
) =>
  getApi<CollectionSmsOptionsResponse>(
    `/case-manager/collection-tasks/${encodeURIComponent(taskId)}/sms-options`,
    {
      params: {
        ...(templateId ? { templateId } : {}),
        ...(receiverKey ? { receiverKey } : {}),
      },
    },
  );

/** 人工发送短信（SMS） */
export const submitCollectionTaskSms = (taskId: string, payload: CollectionSmsRequest) =>
  postApi<void>(`/case-manager/collection-tasks/${encodeURIComponent(taskId)}/sms`, payload);
