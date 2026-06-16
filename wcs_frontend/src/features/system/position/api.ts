import {
  deleteApi,
  getApi,
  postApi,
  putApi,
  type PageInfo,
  type SearchPayload,
} from '@/shared/http';
import type { RoleRecord } from '@/features/system/role/types';
import type { LegacyUser } from '@/features/system/user/types';
import type {
  PositionAssignedRole,
  PositionAssignedUser,
  PositionCreatePayload,
  PositionDetail,
  PositionTreeNode,
  PositionUpdatePayload,
  PositionUserAssignment,
} from './types';

export const getPositionTree = () => getApi<PositionTreeNode[]>('/position/tree');

export const getPositionDetail = (positionId: string) =>
  getApi<PositionDetail>(`/position/detail/${encodeURIComponent(positionId)}`);

export const createPosition = (payload: PositionCreatePayload) =>
  postApi<void>('/position/create', payload);

export const updatePosition = (
  positionId: string,
  payload: PositionUpdatePayload,
) => putApi<void>(`/position/update/${encodeURIComponent(positionId)}`, payload);

export const deletePosition = (positionId: string) =>
  deleteApi<void>(`/position/delete/${encodeURIComponent(positionId)}`);

export const getPositionUsers = (positionId: string) =>
  getApi<PositionAssignedUser[]>(
    `/position/${encodeURIComponent(positionId)}/users`,
  );

export const addPositionUsers = (positionId: string, userIds: string[]) =>
  postApi<void>(`/position/${encodeURIComponent(positionId)}/users/add`, {
    userIds,
  });

export const updatePositionUsers = (
  positionId: string,
  users: PositionUserAssignment[],
) =>
  putApi<void>(`/position/${encodeURIComponent(positionId)}/users`, {
    users,
  });

export const deletePositionUser = (positionId: string, userId: string) =>
  deleteApi<void>(
    `/position/${encodeURIComponent(positionId)}/users/delete/${encodeURIComponent(userId)}`,
  );

export const updatePositionUserPower = (
  positionId: string,
  userId: string,
  power: number,
) =>
  putApi<void>(
    `/position/${encodeURIComponent(positionId)}/users/update-power/${encodeURIComponent(userId)}`,
    { power },
  );

export const getPositionRoles = (positionId: string) =>
  getApi<PositionAssignedRole[]>(
    `/position/${encodeURIComponent(positionId)}/roles`,
  );

export const updatePositionRoles = (positionId: string, roleIds: string[]) =>
  putApi<void>(`/position/${encodeURIComponent(positionId)}/roles`, { roleIds });

export const queryAssignableUsers = () =>
  postApi<PageInfo<LegacyUser>>('/user/query', {
    pageIndex: 1,
    pageSize: 200,
    filters: {},
  } as SearchPayload<Record<string, never>>);

export const queryAssignableRoles = () =>
  postApi<PageInfo<RoleRecord>>('/role/query', {
    pageIndex: 1,
    pageSize: 200,
    filters: {},
  } as SearchPayload<Record<string, never>>);
