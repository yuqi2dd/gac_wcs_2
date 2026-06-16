export type AuthMode = 'mock' | 'legacy-api';

export type LoginCredentials = {
  username: string;
  password: string;
  rememberMe?: boolean;
};

export type ChangePasswordPayload = {
  oldPassword: string;
  newPassword: string;
};

export type PositionSummary = {
  positionId: string;
  positionName: string;
  positionNameEn?: string | null;
  org?: string | null;
};

export type WcsCurrentUser = {
  id: string;
  username: string;
  name: string;
  avatar?: string;
  roles: string[];
  permissions: string[];
};

export type CurrentUserContext = {
  currentUser: WcsCurrentUser;
  positions: PositionSummary[];
  currentPosition?: PositionSummary;
  businessDate?: string;
  permissions: string[];
};

export type AuthSession = {
  token: string;
  userId: string;
  positionId: string;
  currentUser?: WcsCurrentUser;
  positions?: PositionSummary[];
  currentPosition?: PositionSummary;
  businessDate?: string;
  permissions: string[];
};

export type AuthProvider = {
  login(credentials: LoginCredentials): Promise<AuthSession>;
  logout(session?: AuthSession): Promise<void>;
  fetchCurrentUserContext(session: AuthSession): Promise<CurrentUserContext>;
  changePassword(
    session: AuthSession,
    payload: ChangePasswordPayload,
  ): Promise<void>;
  fetchPositions(session: AuthSession): Promise<PositionSummary[]>;
  switchPosition(
    session: AuthSession,
    positionId: string,
  ): Promise<CurrentUserContext>;
};
