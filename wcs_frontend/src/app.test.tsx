import { beforeEach, describe, expect, it, vi } from 'vitest';
import type React from 'react';

const mockReplace = vi.fn();
const mockHistory = {
  location: {
    pathname: '/home/workbench',
    search: '',
    hash: '',
  },
  replace: mockReplace,
};

const mockGetCurrentUserFromStorage = vi.fn();

vi.mock('@umijs/max', () => ({
  history: mockHistory,
  Link: ({ children }: { children: React.ReactNode }) => children,
}));

vi.mock('@/services/auth', () => ({
  getCurrentUserFromStorage: mockGetCurrentUserFromStorage,
}));

vi.mock('@/components', () => ({
  AvatarDropdown: () => null,
  ErrorBoundary: ({ children }: { children: React.ReactNode }) => children,
  Footer: () => null,
  LangDropdown: () => null,
  OfflineBanner: () => null,
}));

vi.mock('@/locales', () => ({
  i18n: {
    changeLanguage: vi.fn(),
    resolvedLanguage: 'zh-CN',
  },
}));

vi.mock('@ant-design/pro-components', () => ({
  SettingDrawer: () => null,
}));

vi.mock('antd', async () => {
  const actual = await vi.importActual('antd');
  return {
    ...actual,
    App: ({ children }: { children: React.ReactNode }) => children,
  };
});

vi.mock('./requestErrorConfig', () => ({
  errorConfig: {},
}));

vi.mock('../config/defaultSettings', () => ({
  default: { navTheme: 'light' },
}));

describe('app getInitialState', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    mockHistory.location = {
      pathname: '/home/workbench',
      search: '',
      hash: '',
    };
  });

  it('should fetch currentUser when not on login page', async () => {
    const { getInitialState } = await import('./app');
    mockGetCurrentUserFromStorage.mockResolvedValue({
      name: '系统管理员',
      roles: ['admin'],
    });

    const state = await getInitialState();

    expect(mockGetCurrentUserFromStorage).toHaveBeenCalled();
    expect(state.currentUser).toEqual({
      name: '系统管理员',
      roles: ['admin'],
    });
    expect(state.settingDrawerOpen).toBe(false);
    expect(state.fetchUserInfo).toBeDefined();
  });

  it('should redirect to login when no currentUser is found', async () => {
    const { getInitialState } = await import('./app');
    mockGetCurrentUserFromStorage.mockResolvedValue(undefined);

    const state = await getInitialState();

    expect(mockReplace).toHaveBeenCalledWith(
      expect.stringContaining('/user/login?redirect='),
    );
    expect(state.currentUser).toBeUndefined();
  });

  it('should not redirect on login page', async () => {
    const { getInitialState } = await import('./app');
    mockHistory.location = {
      pathname: '/user/login',
      search: '',
      hash: '',
    };

    const state = await getInitialState();

    expect(mockGetCurrentUserFromStorage).not.toHaveBeenCalled();
    expect(state.currentUser).toBeUndefined();
  });
});
