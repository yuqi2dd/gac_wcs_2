export type MessageListItem = {
  mrId: number;
  messageId: number;
  msgRead?: string | null;
  senderId?: string | null;
  messageTitle?: string | null;
  messageBody?: string | null;
  createTime?: string | null;
};

export type MessageQueryResponse = {
  items: MessageListItem[];
  total: number;
  page: number;
  size: number;
};

export type MessageReplyItem = {
  replyId: number;
  replierId?: string | null;
  replyBody?: string | null;
  replyTime?: string | null;
};

export type MessageDetail = {
  messageId: number;
  mrId?: number | null;
  senderId?: string | null;
  messageTitle?: string | null;
  messageBody?: string | null;
  createTime?: string | null;
  msgRead?: string | null;
  receiverIds: string[];
  replies: MessageReplyItem[];
};

export type MessageSelectOption = {
  value: string;
  label: string;
};

export type MessagePreAddResponse = {
  positions: MessageSelectOption[];
  users: MessageSelectOption[];
};

export type UnreadCountResponse = {
  count: number;
};
