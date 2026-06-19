import { beforeEach, describe, expect, it, vi } from 'vitest';

const mockReplace = vi.fn();
const mockClearSession = vi.fn();
const mockGetCurrentSession = vi.fn();
const mockWarning = vi.fn();
const mockError = vi.fn();

const mockHistory = {
  location: {
    pathname: '/case/list',
    search: '?tab=mine',
    hash: '#detail',
  },
  replace: mockReplace,
};

vi.mock('@umijs/max', () => ({
  history: mockHistory,
}));

vi.mock('antd', () => ({
  message: {
    warning: mockWarning,
    error: mockError,
  },
}));

vi.mock('@/services/auth', () => ({
  clearSession: mockClearSession,
  getCurrentSession: mockGetCurrentSession,
}));

describe('requestErrorConfig', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    mockHistory.location = {
      pathname: '/case/list',
      search: '?tab=mine',
      hash: '#detail',
    };
  });

  it('shows one warning, clears session, and redirects on 401', async () => {
    const { errorConfig } = await import('./requestErrorConfig');

    await errorConfig.errorConfig.errorHandler({
      response: {
        status: 401,
        data: {
          message: '登录已失效，请重新登录',
        },
      },
    });

    expect(mockClearSession).toHaveBeenCalledTimes(1);
    expect(mockWarning).toHaveBeenCalledWith('登录已失效，请重新登录');
    expect(mockReplace).toHaveBeenCalledWith(
      '/user/login?redirect=%2Fcase%2Flist%3Ftab%3Dmine%23detail',
    );
  });

  it('suppresses duplicate redirect when concurrent 401 responses arrive', async () => {
    const { errorConfig } = await import('./requestErrorConfig');
    const unauthorizedError = {
      response: {
        status: 401,
        data: {
          message: '登录已失效，请重新登录',
        },
      },
    };

    await Promise.all([
      errorConfig.errorConfig.errorHandler(unauthorizedError),
      errorConfig.errorConfig.errorHandler(unauthorizedError),
    ]);

    expect(mockClearSession).toHaveBeenCalledTimes(1);
    expect(mockWarning).toHaveBeenCalledTimes(1);
    expect(mockReplace).toHaveBeenCalledTimes(1);
  });

  it('does not append nested redirect parameters on login page', async () => {
    const { errorConfig } = await import('./requestErrorConfig');
    mockHistory.location = {
      pathname: '/user/login',
      search: '',
      hash: '',
    };

    await errorConfig.errorConfig.errorHandler({
      response: {
        status: 401,
        data: {
          message: '登录已失效，请重新登录',
        },
      },
    });

    expect(mockReplace).toHaveBeenCalledWith('/user/login');
  });

  it('shows regular error message for non-401 responses', async () => {
    const { errorConfig } = await import('./requestErrorConfig');

    await errorConfig.errorConfig.errorHandler({
      message: 'fallback',
      response: {
        status: 500,
        data: {
          message: '系统异常',
        },
      },
    });

    expect(mockClearSession).not.toHaveBeenCalled();
    expect(mockWarning).not.toHaveBeenCalled();
    expect(mockReplace).not.toHaveBeenCalled();
    expect(mockError).toHaveBeenCalledWith('系统异常');
  });

  it('injects auth headers when a session is present', async () => {
    const { errorConfig } = await import('./requestErrorConfig');
    mockGetCurrentSession.mockReturnValue({
      token: 'jwt-token',
      userId: 'U001',
      positionId: 'P001',
    });

    const interceptor = errorConfig.requestInterceptors?.[0] as (config: {
      url?: string;
      method?: string;
      headers?: Record<string, string>;
    }) => {
      headers?: Record<string, string>;
    };

    const result = interceptor({
      url: '/api/demo/read',
      method: 'GET',
      headers: {
        'X-Custom': 'demo',
      },
    });

    expect(result.headers).toEqual({
      Authorization: 'Bearer jwt-token',
      'X-User-Id': 'U001',
      'X-Position-Id': 'P001',
      'X-Custom': 'demo',
    });
  });
});
