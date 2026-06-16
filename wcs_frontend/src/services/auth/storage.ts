import type { AuthSession } from './types';

const STORAGE_KEY = 'wcs.react.auth-session';

const canUseStorage = () => typeof window !== 'undefined';

export const getStoredSession = (): AuthSession | undefined => {
  if (!canUseStorage()) {
    return undefined;
  }

  const raw = window.localStorage.getItem(STORAGE_KEY);
  if (!raw) {
    return undefined;
  }

  try {
    return JSON.parse(raw) as AuthSession;
  } catch {
    window.localStorage.removeItem(STORAGE_KEY);
    return undefined;
  }
};

export const saveSession = (session: AuthSession) => {
  if (!canUseStorage()) {
    return;
  }

  window.localStorage.setItem(STORAGE_KEY, JSON.stringify(session));
};

export const clearSession = () => {
  if (!canUseStorage()) {
    return;
  }

  window.localStorage.removeItem(STORAGE_KEY);
};
