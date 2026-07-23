import { getApi, postApi } from '@/shared/http';
import type {
  MessageDetail,
  MessagePreAddResponse,
  MessageQueryResponse,
  UnreadCountResponse,
} from './types';

/** 顶栏未读数 */
export const fetchUnreadCount = () =>
  getApi<UnreadCountResponse>('/message-notice/unread-count');

export const queryReceiveMessages = (payload: { page: number; size: number }) =>
  getApi<MessageQueryResponse>('/message-notice/message-manage/receive/query', {
    params: payload,
  });

export const querySendMessages = (payload: { page: number; size: number }) =>
  getApi<MessageQueryResponse>('/message-notice/message-manage/send/query', {
    params: payload,
  });

export const fetchMessagePreAdd = () =>
  getApi<MessagePreAddResponse>('/message-notice/message-manage/send/pre-add');

export const sendMessage = (payload: {
  title: string;
  body: string;
  consumerType: 'position' | 'user';
  isPushMessage: string;
  positions?: string[];
  users?: string[];
}) => postApi<void>('/message-notice/message-manage/send', payload);

export const fetchMessageDetail = (payload: {
  messageId: number;
  receiId?: number;
}) =>
  getApi<MessageDetail>('/message-notice/message-manage/detail', {
    params: payload,
  });

export const replyMessage = (payload: {
  messageId: number;
  receiId?: number;
  replyBody: string;
}) => postApi<MessageDetail>('/message-notice/message-manage/reply', payload);

/** 删除回复，对齐旧 RemoveReply */
export const deleteMessageReply = (payload: {
  replyId: number;
  messageId: number;
  receiId?: number;
}) =>
  postApi<MessageDetail>('/message-notice/message-manage/reply/delete', payload);

export const deleteReceiveMessages = (payload: {
  mrIds?: number[];
  receiveId?: number;
  messageId?: number;
}) => postApi<void>('/message-notice/message-manage/receive/delete', payload);

export const deleteSendMessage = (payload: { messageId: number }) =>
  postApi<void>('/message-notice/message-manage/send/delete', payload);

/** 通知顶栏刷新未读数 */
export const UNREAD_MESSAGE_REFRESH_EVENT = 'wcs:unread-message-refresh';

export const notifyUnreadMessageRefresh = () => {
  window.dispatchEvent(new Event(UNREAD_MESSAGE_REFRESH_EVENT));
};
