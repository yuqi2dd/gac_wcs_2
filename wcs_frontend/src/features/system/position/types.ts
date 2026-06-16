export type PositionTreeNode = {
  id: string;
  parentId: string | null;
  name: string;
  nameEn?: string | null;
  desc?: string | null;
  isOutsource?: 'Y' | 'N' | null;
};

export type PositionDetail = {
  positionId: string;
  positionName: string;
  positionNameEn?: string | null;
  positionDesc?: string | null;
  parentPositionId: string;
  isOutsource?: 'Y' | 'N' | null;
};

export type PositionAssignedUser = {
  userId: string;
  employeeNum?: string | null;
  userNameCn?: string | null;
  userNameEn?: string | null;
  phoneNum?: string | null;
  power?: number | null;
};

export type PositionUserAssignment = {
  userId: string;
  power?: number | null;
  capacity?: number | null;
};

export type PositionAssignedRole = {
  roleId: string;
  roleName?: string | null;
  roleNameEn?: string | null;
};

export type PositionCreatePayload = PositionDetail;
export type PositionUpdatePayload = Omit<PositionCreatePayload, 'positionId'>;

export type PositionFormValues = PositionCreatePayload;
