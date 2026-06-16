import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '@core/services/types';

export interface MessageReceiveListItem {
  messageId: number;
  receiveId: number;
  msgRead: 'Y' | 'N' | string;
  senderId: string;
  messageTitle: string;
  messageBody: string;
  createTime?: string | Date | null;
}

export interface MessageSendListItem {
  messageId: number;
  messageTitle: string;
  messageBody: string;
  createTime?: string | Date | null;
  receiverIds?: string | null;
}

export interface MessageReplyItem {
  replyId: string;
  replierId: string;
  replyTime?: string | Date | null;
  replyBody: string;
}

export interface MessageDetail {
  messageId: number;
  messageTitle: string;
  messageBody: string;
  createTime?: string | Date | null;
  senderId: string;
  msgRead?: string | null;
  receiverIds?: string[];
  replies?: MessageReplyItem[];
}

export interface MessageReceiveQueryRequest {
  messageTitle?: string;
  senderId?: string;
  msgRead?: string;
  startDate?: string;
  endDate?: string;
}

export interface MessageSendQueryRequest {
  messageTitle?: string;
  receiverId?: string;
  startDate?: string;
  endDate?: string;
}

export interface MessageReplyRequest {
  messageId: number;
  replyBody: string;
}

export interface MessageCreateRequest {
  messageTitle: string;
  messageBody: string;
  receiverIds: string[];
}

export interface MessageUserOption {
  value: string;
  label: string;
}

export interface MessageOptionsResponse {
  users: MessageUserOption[];
}

@Injectable({ providedIn: 'root' })
export class MessageManagementService {
  private http = inject(BaseHttpService);

  queryReceive(req: SearchCommonVO<MessageReceiveQueryRequest>): Observable<PageInfo<MessageReceiveListItem>> {
    return this.http.post('/message/receive/query', req);
  }

  querySend(req: SearchCommonVO<MessageSendQueryRequest>): Observable<PageInfo<MessageSendListItem>> {
    return this.http.post('/message/send/query', req);
  }

  detail(messageId: number, receiveId?: number | null): Observable<MessageDetail> {
    return this.http.get(`/message/detail/${encodeURIComponent(String(messageId))}`, receiveId ? { receiveId } : undefined);
  }

  markRead(receiveId: number): Observable<void> {
    return this.http.put(`/message/receive/read/${encodeURIComponent(String(receiveId))}`, undefined, { needSuccessInfo: true });
  }

  deleteReceive(receiveId: number): Observable<void> {
    return this.http.delete(`/message/receive/${encodeURIComponent(String(receiveId))}`, undefined, { needSuccessInfo: true });
  }

  deleteSend(messageId: number): Observable<void> {
    return this.http.delete(`/message/send/${encodeURIComponent(String(messageId))}`, undefined, { needSuccessInfo: true });
  }

  reply(req: MessageReplyRequest): Observable<void> {
    return this.http.post('/message/reply', req, { needSuccessInfo: true });
  }

  create(req: MessageCreateRequest): Observable<number> {
    return this.http.post('/message/create', req, { needSuccessInfo: true });
  }

  options(): Observable<MessageOptionsResponse> {
    return this.http.get('/message/options');
  }
}
