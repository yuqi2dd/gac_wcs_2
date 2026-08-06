import { request } from '@umijs/max';
import type {
  AuthProvider,
  AuthSession,
  ChangePasswordPayload,
  LoginCredentials,
  PositionSummary,
} from '../types';
import { MENU_PERMISSION_RULES } from './menu-permission-map';

type ApiEnvelope<T> = {
  success: boolean;
  code: number;
  message: string;
  data: T;
  traceId?: string;
};

type PublicKeyResponse = {
  algorithm: string;
  publicKey: string;
  cipherTextPrefix: string;
};

type QuietLoginResponse = {
  actionResult?: string;
  userId: string;
  positionId: string;
  accessToken?: string;
  token?: string;
  actionMessage?: string;
};

type LegacyHomePosition = {
  positionId: string;
  positionName: string;
  positionNameEn?: string | null;
  org?: string | null;
};

type LegacyMenuItem = {
  url?: string | null;
  subMenus?: LegacyMenuItem[] | null;
};

type LegacyHomeResponse = {
  position: LegacyHomePosition;
  positions: LegacyHomePosition[];
  menuMap?: Record<string, LegacyMenuItem>;
  businessDate?: string;
};

const unwrapResponse = <T>(response: ApiEnvelope<T>) => {
  if (!response.success || response.code !== 200) {
    throw new Error(response.message || '请求失败');
  }

  return response.data;
};

const toBase64 = (buffer: ArrayBuffer) => {
  let binary = '';
  const bytes = new Uint8Array(buffer);
  bytes.forEach((item) => {
    binary += String.fromCharCode(item);
  });
  return window.btoa(binary);
};

const decodeBase64 = (value: string) => {
  const binary = window.atob(value);
  const bytes = new Uint8Array(binary.length);
  for (let index = 0; index < binary.length; index += 1) {
    bytes[index] = binary.charCodeAt(index);
  }
  return bytes.buffer;
};

const parseJwtPayload = (token: string) => {
  try {
    const segments = token.split('.');
    if (segments.length < 2) {
      return {};
    }

    const payload = segments[1]
      .replace(/-/g, '+')
      .replace(/_/g, '/')
      .padEnd(Math.ceil(segments[1].length / 4) * 4, '=');

    return JSON.parse(window.atob(payload)) as Record<string, string>;
  } catch {
    return {};
  }
};

const flattenUrls = (menuItem?: LegacyMenuItem | null): string[] => {
  if (!menuItem) {
    return [];
  }

  const current = menuItem.url ? [menuItem.url] : [];
  const children = (menuItem.subMenus ?? []).flatMap((item) => flattenUrls(item));
  return [...current, ...children];
};

/** 规范化菜单 URL：补全前导 /，去掉 query 用于 path 匹配前的原串仍保留。 */
const normalizeMenuUrl = (url: string) => {
  const trimmed = url.trim();
  if (!trimmed) {
    return '';
  }
  return trimmed.startsWith('/') ? trimmed : `/${trimmed}`;
};

const matchesPath = (url: string, pattern: string) => {
  const normalized = normalizeMenuUrl(url);
  const pathOnly = normalized.split('?')[0];
  return (
    pathOnly === pattern ||
    pathOnly.startsWith(`${pattern}/`) ||
    normalized.startsWith(`${pattern}?`)
  );
};

/**
 * 根据 /home menuMap 推导前端权限码（表驱动，见 menu-permission-map.ts）。
 * 中期应由后端直接下发 permission codes。
 */
export const derivePermissions = (menuMap?: Record<string, LegacyMenuItem>) => {
  const urls = Object.values(menuMap ?? {}).flatMap((item) => flattenUrls(item));
  const permissions = new Set<string>();

  for (const rule of MENU_PERMISSION_RULES) {
    const hitPath = rule.paths.some((pattern) =>
      urls.some((url) => matchesPath(url, pattern)),
    );
    const hitLegacy = (rule.legacyMatchers ?? []).some((matcher) =>
      urls.some((url) => url.includes(matcher)),
    );
    if (hitPath || hitLegacy) {
      for (const permission of rule.permissions) {
        permissions.add(permission);
      }
    }
  }

  return Array.from(permissions);
};

const toPositionSummary = (
  position?: LegacyHomePosition,
): PositionSummary | undefined =>
  position
    ? {
        positionId: position.positionId,
        positionName: position.positionName,
        positionNameEn: position.positionNameEn,
        org: position.org,
      }
    : undefined;

const legacyApiProvider: AuthProvider = {
  async login(credentials: LoginCredentials) {
    const keyInfo = unwrapResponse(
      await request<ApiEnvelope<PublicKeyResponse>>('/login/public-key', {
        method: 'GET',
        skipErrorHandler: true,
      }),
    );

    if (!keyInfo.publicKey || !keyInfo.cipherTextPrefix) {
      throw new Error('登录公钥响应不完整');
    }

    if (
      keyInfo.algorithm &&
      !keyInfo.algorithm.toUpperCase().includes('RSA-OAEP')
    ) {
      throw new Error(`暂不支持的登录加密算法：${keyInfo.algorithm}`);
    }

    // Web Crypto 的 SubtleCrypto 仅在安全上下文（HTTPS / localhost）下可用。
    // 公网IP使用普通HTTP时不存在 crypto.subtle；后端会接收明文，
    // 前提是该值没有带上 cipherTextPrefix 前缀（参见 LoginCredentialCryptoService）。
    let userName = credentials.username;
    let password = credentials.password;

    if (window.crypto?.subtle) {
      const publicKey = await window.crypto.subtle.importKey(
        'spki',
        decodeBase64(keyInfo.publicKey),
        { name: 'RSA-OAEP', hash: 'SHA-256' },
        false,
        ['encrypt'],
      );

      const encryptField = async (value: string) => {
        const encrypted = await window.crypto.subtle.encrypt(
          { name: 'RSA-OAEP' },
          publicKey,
          new TextEncoder().encode(value),
        );
        return `${keyInfo.cipherTextPrefix}${toBase64(encrypted)}`;
      };

      userName = await encryptField(credentials.username);
      password = await encryptField(credentials.password);
    } else {
      console.warn(
        '[auth] Web Crypto unavailable (use HTTPS or localhost). Falling back to plaintext login credentials.',
      );
    }

    const result = unwrapResponse(
      await request<ApiEnvelope<QuietLoginResponse>>('/login/quiet-logon', {
        method: 'POST',
        skipErrorHandler: true,
        data: {
          userName,
          password,
          actionType: 'doLogin',
        },
      }),
    );

    if (
      result.actionResult &&
      result.actionResult.toLowerCase() !== 'success'
    ) {
      throw new Error(result.actionMessage || '用户名或密码错误');
    }

    const token = result.accessToken ?? result.token;
    if (!token || !result.userId || !result.positionId) {
      throw new Error(result.actionMessage || '登录成功，但返回的会话信息不完整');
    }

    const payload = parseJwtPayload(token);
    const username = payload.userName ?? credentials.username;

    return {
      token,
      userId: result.userId,
      positionId: result.positionId,
      currentUser: {
        id: String(payload.sub ?? result.userId),
        username,
        name: payload.userName ?? username,
        roles: [],
        permissions: [],
      },
      permissions: [],
    };
  },

  async logout() {
    try {
      await request<ApiEnvelope<null>>('/login/logout', {
        method: 'POST',
        skipErrorHandler: true,
        data: {},
      });
    } catch {}
  },

  async fetchCurrentUserContext(session: AuthSession) {
    const homeData = unwrapResponse(
      await request<ApiEnvelope<LegacyHomeResponse>>('/home', {
        method: 'GET',
        skipErrorHandler: true,
        headers: {
          Authorization: `Bearer ${session.token}`,
          'X-User-Id': session.userId,
          'X-Position-Id': session.positionId,
        },
      }),
    );

    const payload = parseJwtPayload(session.token);
    const permissions = derivePermissions(homeData.menuMap);
    const roles = permissions.includes('case-manager.task-reassign.execute')
      ? ['admin']
      : ['collector'];

    return {
      currentUser: {
        id: String(payload.sub ?? session.userId),
        username: String(
          payload.userName ?? session.currentUser?.username ?? session.userId,
        ),
        name: String(payload.userName ?? session.currentUser?.name ?? session.userId),
        roles,
        permissions,
      },
      positions: (homeData.positions ?? []).map((item) => ({
        positionId: item.positionId,
        positionName: item.positionName,
        positionNameEn: item.positionNameEn,
        org: item.org,
      })),
      currentPosition: toPositionSummary(homeData.position),
      businessDate: homeData.businessDate,
      permissions,
    };
  },

  async changePassword(session, payload: ChangePasswordPayload) {
    unwrapResponse(
      await request<ApiEnvelope<null>>('/user/psd', {
        method: 'PUT',
        skipErrorHandler: true,
        data: {
          id: session.userId,
          oldPassword: payload.oldPassword,
          newPassword: payload.newPassword,
        },
      }),
    );
  },

  async fetchPositions(session) {
    const context = await this.fetchCurrentUserContext(session);
    return context.positions;
  },

  async switchPosition(session, positionId) {
    return this.fetchCurrentUserContext({
      ...session,
      positionId,
    });
  },
};

export default legacyApiProvider;
