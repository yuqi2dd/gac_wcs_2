import legacyApiProvider from './provider/legacy-api';
import mockProvider from './provider/mock';
import { clearSession, getStoredSession, saveSession } from './storage';
import type {
  AuthMode,
  AuthProvider,
  AuthSession,
  ChangePasswordPayload,
  CurrentUserContext,
  LoginCredentials,
  PositionSummary,
  WcsCurrentUser,
} from './types';

export type {
  AuthMode,
  AuthSession,
  ChangePasswordPayload,
  CurrentUserContext,
  LoginCredentials,
  PositionSummary,
  WcsCurrentUser,
};

type AuthRuntimeConfig = {
  authMode: AuthMode;
  apiBaseUrl: string;
};

const getAuthRuntimeConfig = (): AuthRuntimeConfig => ({
  authMode:
    typeof window === 'undefined'
      ? 'mock'
      : (window.__WCS_ENV__?.authMode ?? 'mock'),
  apiBaseUrl:
    typeof window === 'undefined' ? '' : (window.__WCS_ENV__?.apiBaseUrl ?? ''),
});

export const getAuthMode = () => getAuthRuntimeConfig().authMode;

const getProvider = (): AuthProvider =>
  getAuthMode() === 'legacy-api' ? legacyApiProvider : mockProvider;

const mergeSessionContext = (
  session: AuthSession,
  context: CurrentUserContext,
): AuthSession => ({
  ...session,
  currentUser: context.currentUser,
  positions: context.positions,
  currentPosition: context.currentPosition,
  businessDate: context.businessDate,
  permissions: context.permissions,
});

export const getCurrentSession = () => getStoredSession();

export const getCurrentUserFromStorage = async (): Promise<
  WcsCurrentUser | undefined
> => getStoredSession()?.currentUser;

export const getAccessToken = () => getStoredSession()?.token;

export const login = async (credentials: LoginCredentials) => {
  const session = await getProvider().login(credentials);
  saveSession(session);
  return session;
};

export const logout = async () => {
  const session = getStoredSession();
  try {
    await getProvider().logout(session);
  } finally {
    clearSession();
  }
};

export const fetchCurrentUserContext = async () => {
  const session = getStoredSession();
  if (!session) {
    throw new Error('未找到当前会话');
  }

  const context = await getProvider().fetchCurrentUserContext(session);
  const merged = mergeSessionContext(session, context);
  saveSession(merged);
  return context;
};

export const fetchPositions = async (): Promise<PositionSummary[]> => {
  const session = getStoredSession();
  if (!session) {
    return [];
  }

  const positions = await getProvider().fetchPositions(session);
  saveSession({
    ...session,
    positions,
  });
  return positions;
};

export const switchPosition = async (positionId: string) => {
  const session = getStoredSession();
  if (!session) {
    throw new Error('未找到当前会话');
  }

  const nextSession: AuthSession = {
    ...session,
    positionId,
  };

  saveSession(nextSession);

  try {
    const context = await getProvider().switchPosition(nextSession, positionId);
    const merged = mergeSessionContext(nextSession, context);
    saveSession(merged);
    return context;
  } catch (error) {
    saveSession(session);
    throw error;
  }
};

export const changePassword = async (payload: ChangePasswordPayload) => {
  const session = getStoredSession();
  if (!session) {
    throw new Error('未找到当前会话');
  }

  await getProvider().changePassword(session, payload);
};

export { clearSession, getStoredSession, saveSession };
