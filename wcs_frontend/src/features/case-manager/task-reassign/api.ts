import { getApi, postApi, type PageInfo, type SearchPayload } from '@/shared/http';
import type {
  TaskReassignAssigneeOption,
  TaskReassignBatchRequest,
  TaskReassignBatchResult,
  TaskReassignCancelRequest,
  TaskReassignFilters,
  TaskReassignRecord,
} from './types';

export const queryTaskReassignList = (
  payload: SearchPayload<TaskReassignFilters>,
) =>
  postApi<PageInfo<TaskReassignRecord>>('/case-manager/task-reassign/query', payload);

export const getTaskReassignAssignees = (caseType?: string) =>
  getApi<TaskReassignAssigneeOption[]>('/case-manager/task-reassign/assignees', {
    params: caseType ? { caseType } : {},
  });

export const submitTaskReassign = (payload: TaskReassignBatchRequest) =>
  postApi<TaskReassignBatchResult>('/case-manager/task-reassign/reassign', payload);

export const cancelTaskReassign = (payload: TaskReassignCancelRequest) =>
  postApi<TaskReassignBatchResult>('/case-manager/task-reassign/cancel', payload);
