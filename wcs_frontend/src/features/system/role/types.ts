import type { ModelRecord } from '@/features/system-admin/model/types';

export type RoleRecord = {
  roleId: string;
  roleName?: string | null;
  roleNameEn?: string | null;
  roleDesc?: string | null;
  roleDescEn?: string | null;
};

export type RoleFilters = Partial<Pick<RoleRecord, 'roleId' | 'roleName'>>;

export type RoleCreatePayload = RoleRecord;
export type RoleUpdatePayload = Omit<RoleCreatePayload, 'roleId'>;

export type RoleAssignedModel = Pick<
  ModelRecord,
  'modelId' | 'modelName' | 'modelNameEng'
>;
