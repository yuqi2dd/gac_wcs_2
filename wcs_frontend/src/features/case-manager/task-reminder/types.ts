export type TaskReminderListItem = {
  remindId: string;
  contractNo?: string | null;
  businessPartnerName?: string | null;
  overdueDd?: string | null;
  totalOdAmt?: string | null;
  taskCategoryName?: string | null;
  taskPositionName?: string | null;
  createDate?: string | null;
  status?: string | null;
};

export type TaskReminderQueryResponse = {
  items: TaskReminderListItem[];
  total: number;
  page: number;
  size: number;
};

export type TaskReminderDetail = {
  remindId: string;
  content?: string | null;
  status?: string | null;
};

export type TaskReminderOpenRequest = {
  remindId: string;
};

export type TaskReminderDeleteRequest = {
  remindIds: string[];
};
