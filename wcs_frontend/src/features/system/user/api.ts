import {
  deleteApi,
  getApi,
  postApi,
  putApi,
  type PageInfo,
  type SearchPayload,
} from '@/shared/http';
import type {
  LegacyUser,
  UserCreatePayload,
  UserFilters,
  UserPositionDto,
  UserRoleDto,
  UserUpdatePayload,
} from './types';

export const queryUsers = (payload: SearchPayload<UserFilters>) =>
  postApi<PageInfo<LegacyUser>>('/user/query', payload);

export const getUserDetail = (userId: string) =>
  getApi<LegacyUser>(`/user/detail/${encodeURIComponent(userId)}`);

export const createUser = (payload: UserCreatePayload) =>
  postApi<void>('/user/create', payload);

export const updateUser = (userId: string, payload: UserUpdatePayload) =>
  putApi<void>(`/user/update/${encodeURIComponent(userId)}`, payload);

export const deleteUser = (userId: string) =>
  deleteApi<void>(`/user/delete/${encodeURIComponent(userId)}`);

export const getUserPositions = (userId: string) =>
  getApi<UserPositionDto[]>(`/user/positions/${encodeURIComponent(userId)}`);

export const getUserRoles = (userId: string) =>
  getApi<UserRoleDto[]>(`/user/roles/${encodeURIComponent(userId)}`);
