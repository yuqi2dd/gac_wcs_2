import type React from 'react';
import { beforeEach, describe, expect, it, vi } from 'vitest';

const mockReplace = vi.fn();
const mockFetchCurrentUserContext = vi.fn();
const mockGetCurrentSession = vi.fn();
const mockHistory = {
  location: {
    pathname: '/home/workbench',
    search: '',
    hash: '',
  },
  replace: mockReplace,
};

vi.mock('@umijs/max', () => ({
  history: mockHistory,
  Link: ({ children }: { children: React.ReactNode }) => children,
}));

vi.mock('@/services/auth', () => ({
  clearSession: vi.fn(),
  fetchCurrentUserContext: mockFetchCurrentUserContext,
  getCurrentSession: mockGetCurrentSession,
}));

vi.mock('@/components', () => ({
  AppTabsLayout: ({ children }: { children: React.ReactNode }) => children,
  AvatarDropdown: () => null,
  collectOpenKeys: () => [],
  ErrorBoundary: ({ children }: { children: React.ReactNode }) => children,
  filterMenuByKeyword: (menus: unknown[]) => menus,
  Footer: () => null,
  HeaderStatus: () => null,
  LangDropdown: () => null,
  MenuSearch: () => null,
  OfflineBanner: () => null,
  PositionDropdown: () => null,
}));

vi.mock('@/locales', () => ({
  getProLocaleMessages: vi.fn(() => ({})),
  i18n: {
    t: vi.fn((value: string) => value),
  },
}));

vi.mock('@/services/auth/preferences', () => ({
  fromLayoutSettings: vi.fn(),
  getStoredPreferences: vi.fn(() => ({})),
  savePreferences: vi.fn(),
  toLayoutSettings: vi.fn(() => ({})),
}));

vi.mock('@ant-design/pro-components', () => ({
  ProConfigProvider: ({ children }: { children: React.ReactNode }) => children,
  SettingDrawer: () => null,
  createIntl: vi.fn(() => ({})),
}));

vi.mock('react-i18next', () => ({
  I18nextProvider: ({ children }: { children: React.ReactNode }) => children,
  useTranslation: () => ({
    i18n: {
      resolvedLanguage: 'zh-CN',
    },
  }),
}));

vi.mock('antd', () => ({
  App: ({ children }: { children: React.ReactNode }) => children,
  ConfigProvider: ({ children }: { children: React.ReactNode }) => children,
  Watermark: ({ children }: { children: React.ReactNode }) => children,
}));

vi.mock('antd/locale/en_US', () => ({
  default: {},
}));

vi.mock('antd/locale/zh_CN', () => ({
  default: {},
}));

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
    mockGetCurrentSession.mockReturnValue({ token: 'token' });
    mockFetchCurrentUserContext.mockResolvedValue({
      currentUser: {
        name: '系统管理员',
        roles: ['admin'],
      },
      currentPosition: {
        positionId: 'P1',
        positionName: '主管',
      },
      positions: [
        {
          positionId: 'P1',
          positionName: '主管',
        },
      ],
      businessDate: '2026-06-20',
      permissions: ['system.user.view'],
    });

    const state = await getInitialState();

    expect(mockGetCurrentSession).toHaveBeenCalled();
    expect(mockFetchCurrentUserContext).toHaveBeenCalled();
    expect(state.currentUser).toEqual({
      name: '系统管理员',
      roles: ['admin'],
    });
    expect(state.currentPosition).toEqual({
      positionId: 'P1',
      positionName: '主管',
    });
    expect(state.settingDrawerOpen).toBe(false);
    expect(state.fetchUserInfo).toBeDefined();
  });

  it('should redirect to login when no session is found', async () => {
    const { getInitialState } = await import('./app');
    mockGetCurrentSession.mockReturnValue(undefined);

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

    expect(mockGetCurrentSession).not.toHaveBeenCalled();
    expect(state.currentUser).toBeUndefined();
  });

  it('should not redirect when session exists but currentUser is not ready on page change', async () => {
    const { layout } = await import('./app');
    mockGetCurrentSession.mockReturnValue({ token: 'token' });

    const runtimeLayout = layout({
      initialState: {},
      setInitialState: vi.fn(),
    });

    runtimeLayout.onPageChange?.();

    expect(mockReplace).not.toHaveBeenCalled();
  });
});
