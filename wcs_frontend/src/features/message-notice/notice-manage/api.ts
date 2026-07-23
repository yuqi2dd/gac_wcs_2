import { getApi, postApi } from '@/shared/http';
import type {
  NoticeDetail,
  NoticePreAddResponse,
  NoticeQueryResponse,
} from './types';

export const queryNotices = () =>
  getApi<NoticeQueryResponse>('/message-notice/notice-manage/query');

export const fetchNoticePreAdd = () =>
  getApi<NoticePreAddResponse>('/message-notice/notice-manage/pre-add');

export const saveNotice = (payload: {
  title: string;
  body: string;
  invalidDate: string;
  isPushMessage: string;
  roles: string[];
}) => postApi<void>('/message-notice/notice-manage/save', payload);

export const fetchNoticeDetail = (noticeId: number) =>
  getApi<NoticeDetail>('/message-notice/notice-manage/detail', {
    params: { noticeId },
  });

export const fetchNoticePreUpdate = (noticeId: number) =>
  getApi<NoticeDetail>('/message-notice/notice-manage/pre-update', {
    params: { noticeId },
  });

export const updateNotice = (payload: {
  noticeId: number;
  title: string;
  body: string;
  invalidDate: string;
}) => postApi<void>('/message-notice/notice-manage/update', payload);

export const deleteNotice = (payload: { noticeId: number }) =>
  postApi<void>('/message-notice/notice-manage/delete', payload);
