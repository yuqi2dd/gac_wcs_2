export type NoticeListItem = {
  noticeId: number;
  title?: string | null;
  body?: string | null;
  createUser?: string | null;
  createDatetime?: string | null;
  modifyUser?: string | null;
  modifyDatetime?: string | null;
  invalidDate?: string | null;
  canEdit: boolean;
};

export type NoticeQueryResponse = {
  items: NoticeListItem[];
};

export type NoticeRoleOption = {
  roleId: string;
  roleName: string;
};

export type NoticePreAddResponse = {
  roles: NoticeRoleOption[];
  invalidDate: string;
};

export type NoticeDetail = {
  noticeId: number;
  title?: string | null;
  body?: string | null;
  createUser?: string | null;
  createDatetime?: string | null;
  modifyUser?: string | null;
  modifyDatetime?: string | null;
  invalidDate?: string | null;
  canEdit: boolean;
};
