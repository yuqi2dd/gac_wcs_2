import { deleteApi, getApi, postApi } from '@/shared/http';
import type {
  TaskCategoryDetailResponse,
  TaskCategoryPreAddResponse,
  TaskCategoryPreUpdateResponse,
  TaskCategoryQueryFilters,
  TaskCategoryQueryResponse,
  TaskCategorySaveRequest,
} from './types';

export const queryTaskCategories = (payload: {
  page: number;
  size: number;
  filters?: TaskCategoryQueryFilters;
}) =>
  getApi<TaskCategoryQueryResponse>('/wcs/task/taskcategory/query', {
    params: {
      page: payload.page,
      size: payload.size,
      ...(payload.filters ?? {}),
    },
  });

export const getTaskCategoryPreAdd = () =>
  getApi<TaskCategoryPreAddResponse>('/wcs/task/taskcategory/preadd');

export const createTaskCategory = (payload: TaskCategorySaveRequest) =>
  postApi<void>('/wcs/task/taskcategory/add', payload);

export const getTaskCategoryPreUpdate = (taskCategoryId: string) =>
  getApi<TaskCategoryPreUpdateResponse>('/wcs/task/taskcategory/preupdate', {
    params: { taskCategoryId },
  });

export const updateTaskCategory = (payload: TaskCategorySaveRequest) =>
  postApi<void>('/wcs/task/taskcategory/update', payload);

export const getTaskCategoryDetail = (taskCategoryId: string) =>
  getApi<TaskCategoryDetailResponse>('/wcs/task/taskcategory/viewdetail', {
    params: { taskCategoryId },
  });

export const deleteTaskCategory = (taskCategoryId: string) =>
  deleteApi<void>(
    `/wcs/task/taskcategory/remove/${encodeURIComponent(taskCategoryId)}`,
  );
