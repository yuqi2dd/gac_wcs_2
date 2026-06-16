export type LegacyUser = {
  userId: string;
  employeeNum?: string | null;
  employeeIdNum?: string | null;
  userNameCn?: string | null;
  userNameEn?: string | null;
  salaryClass?: string | null;
  employeeOutName?: string | null;
  phoneNum?: string | null;
  phoneExtNum?: string | null;
  joinDate?: string | null;
  dimissionDate?: string | null;
  nativePlace?: string | null;
  kpiResult?: string | null;
  mlId?: string | null;
  loginS?: number | null;
  loginE?: number | null;
  pwdDteS?: string | null;
  pwdDteE?: string | null;
  haltCode?: 'Y' | 'N' | null;
  haltReason?: string | null;
  haltDate?: string | null;
  lstLoginTime?: string | null;
  createTime?: string | null;
  updateTime?: string | null;
  memo?: string | null;
};

export type UserFilters = Partial<
  Pick<LegacyUser, 'userId' | 'employeeNum' | 'userNameCn' | 'phoneNum'>
>;

export type UserPositionDto = {
  positionId: string;
  positionName?: string | null;
  positionNameEn?: string | null;
};

export type UserRoleDto = {
  roleId: string;
  roleName?: string | null;
  roleNameEn?: string | null;
};

export type UserCreatePayload = LegacyUser & {
  password: string;
};

export type UserUpdatePayload = Partial<Omit<UserCreatePayload, 'userId'>>;
