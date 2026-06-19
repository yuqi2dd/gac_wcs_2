import { history } from '@umijs/max';
import { message } from 'antd';
import { clearSession, getCurrentSession } from '@/services/auth';

let isHandlingUnauthorized = false;

const redirectToLogin = () => {
  const { pathname, search, hash } = history.location;
  const redirect = pathname.startsWith('/user/login')
    ? ''
    : `?redirect=${encodeURIComponent(pathname + search + hash)}`;
  history.replace(`/user/login${redirect}`);
};

const handleUnauthorized = async (error?: {
  response?: { data?: { message?: string } };
}) => {
  if (isHandlingUnauthorized) {
    return;
  }

  isHandlingUnauthorized = true;
  try {
    clearSession();
    message.warning(error?.response?.data?.message ?? '登录已失效，请重新登录');
    redirectToLogin();
  } finally {
    queueMicrotask(() => {
      isHandlingUnauthorized = false;
    });
  }
};

export const errorConfig = {
  errorConfig: {
    errorHandler: async (error: {
      message?: string;
      response?: { status?: number; data?: { message?: string } };
    }) => {
      if (error?.response?.status === 401) {
        await handleUnauthorized(error);
        return;
      }

      message.error(
        error?.response?.data?.message ?? error?.message ?? '请求失败，请稍后重试',
      );
    },
  },
  requestInterceptors: [
    (config: {
      url?: string;
      method?: string;
      headers?: Record<string, string>;
    }) => {
      if (process.env.NODE_ENV !== 'production' && config.url) {
        console.debug('[API]', (config.method ?? 'GET').toUpperCase(), config.url);
      }

      const session = getCurrentSession();
      if (!session) {
        return config;
      }

      return {
        ...config,
        headers: {
          Authorization: `Bearer ${session.token}`,
          'X-User-Id': session.userId,
          'X-Position-Id': session.positionId,
          ...config.headers,
        },
      };
    },
  ],
  responseInterceptors: [],
};
