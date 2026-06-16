import { deleteApi, getApi, postApi, putApi } from '@/shared/http';
import type {
  CategoryPositionCreateRequest,
  CategoryPositionDetailDto,
  CategoryPositionItemDto,
  CategoryPositionPreAddResponse,
  CategoryPositionUpdateRequest,
  TaskCategoryOptionDto,
} from './types';

export const getCategoryPositionCategories = () =>
  getApi<TaskCategoryOptionDto[]>('/category-position/categories');

export const queryCategoryPositions = (taskCategoryId: string) =>
  getApi<CategoryPositionItemDto[]>('/category-position/list', {
    params: { taskCategoryId },
  });

export const getCategoryPositionPreAdd = (taskCategoryId: string) =>
  getApi<CategoryPositionPreAddResponse>('/category-position/pre-add', {
    params: { taskCategoryId },
  });

export const createCategoryPosition = (payload: CategoryPositionCreateRequest) =>
  postApi<void>('/category-position/create', payload);

export const getCategoryPositionDetail = (
  taskCategoryId: string,
  positionId: string,
) =>
  getApi<CategoryPositionDetailDto>(
    `/category-position/detail/${encodeURIComponent(taskCategoryId)}/${encodeURIComponent(positionId)}`,
  );

export const updateCategoryPosition = (
  taskCategoryId: string,
  positionId: string,
  payload: CategoryPositionUpdateRequest,
) =>
  putApi<void>(
    `/category-position/update/${encodeURIComponent(taskCategoryId)}/${encodeURIComponent(positionId)}`,
    payload,
  );

export const deleteCategoryPosition = (
  taskCategoryId: string,
  positionId: string,
) =>
  deleteApi<void>(
    `/category-position/delete/${encodeURIComponent(taskCategoryId)}/${encodeURIComponent(positionId)}`,
  );
