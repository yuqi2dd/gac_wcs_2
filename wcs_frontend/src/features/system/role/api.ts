import {
  deleteApi,
  getApi,
  postApi,
  putApi,
  type PageInfo,
  type SearchPayload,
} from '@/shared/http';
import type {
  ModelFilters,
  ModelRecord,
} from '@/features/system-admin/model/types';
import type {
  RoleAssignedModel,
  RoleCreatePayload,
  RoleFilters,
  RoleRecord,
  RoleUpdatePayload,
} from './types';

export const queryRoles = (payload: SearchPayload<RoleFilters>) =>
  postApi<PageInfo<RoleRecord>>('/role/query', payload);

export const getRoleDetail = (roleId: string) =>
  getApi<RoleRecord>(`/role/detail/${encodeURIComponent(roleId)}`);

export const createRole = (payload: RoleCreatePayload) =>
  postApi<void>('/role/create', payload);

export const updateRole = (roleId: string, payload: RoleUpdatePayload) =>
  putApi<void>(`/role/update/${encodeURIComponent(roleId)}`, payload);

export const deleteRole = (roleId: string) =>
  deleteApi<void>(`/role/delete/${encodeURIComponent(roleId)}`);

export const getRoleModels = (roleId: string) =>
  getApi<RoleAssignedModel[]>(`/role/${encodeURIComponent(roleId)}/models`);

export const updateRoleModels = (roleId: string, modelIds: string[]) =>
  putApi<void>(`/role/${encodeURIComponent(roleId)}/models`, { modelIds });

export const queryAssignableModels = () =>
  postApi<PageInfo<ModelRecord>>('/model/query', {
    pageIndex: 1,
    pageSize: 200,
    filters: {},
  } as SearchPayload<ModelFilters>);
