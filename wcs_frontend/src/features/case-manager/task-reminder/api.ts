import { getApi, postApi } from '@/shared/http';
import type {
  TaskReminderDeleteRequest,
  TaskReminderDetail,
  TaskReminderOpenRequest,
  TaskReminderQueryResponse,
} from './types';

export const queryTaskReminders = (payload: { page: number; size: number }) =>
  getApi<TaskReminderQueryResponse>('/wcs/case-manager/task-reminder/query', {
    params: {
      page: payload.page,
      size: payload.size,
    },
  });

export const openTaskReminder = (payload: TaskReminderOpenRequest) =>
  postApi<TaskReminderDetail>('/wcs/case-manager/task-reminder/open', payload);

export const deleteTaskReminders = (payload: TaskReminderDeleteRequest) =>
  postApi<void>('/wcs/case-manager/task-reminder/delete', payload);
