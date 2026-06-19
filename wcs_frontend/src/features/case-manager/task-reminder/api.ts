import { getApi, postApi } from '@/shared/http';
import type {
  TaskReminderDeleteRequest,
  TaskReminderDetail,
  TaskReminderOpenRequest,
  TaskReminderQueryResponse,
} from './types';

export const queryTaskReminders = (payload: { page: number; size: number }) =>
  getApi<TaskReminderQueryResponse>('/case-manager/task-reminder/query', {
    params: {
      page: payload.page,
      size: payload.size,
    },
  });

export const openTaskReminder = (payload: TaskReminderOpenRequest) =>
  postApi<TaskReminderDetail>('/case-manager/task-reminder/open', payload);

export const deleteTaskReminders = (payload: TaskReminderDeleteRequest) =>
  postApi<void>('/case-manager/task-reminder/delete', payload);
