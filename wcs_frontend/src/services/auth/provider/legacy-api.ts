import { request } from '@umijs/max';
import type {
  AuthProvider,
  AuthSession,
  ChangePasswordPayload,
  LoginCredentials,
  PositionSummary,
} from '../types';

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

export const derivePermissions = (menuMap?: Record<string, LegacyMenuItem>) => {
  const urls = Object.values(menuMap ?? {}).flatMap((item) => flattenUrls(item));
  const permissions = new Set<string>();
  const hasUrl = (...patterns: string[]) =>
    urls.some((item) =>
      patterns.some(
        (pattern) =>
          item === pattern ||
          item.startsWith(`${pattern}/`) ||
          item.startsWith(`${pattern}?`),
      ),
    );

  if (hasUrl('/collection-query/task-query')) {
    permissions.add('collection-query.task-query.view');
  }

  if (hasUrl('/collection-query/contract-query')) {
    permissions.add('collection-query.contract-query.view');
  }

  if (hasUrl('/collection-query/case-query')) {
    permissions.add('collection-query.case-query.view');
  }

  if (hasUrl('/collection-query/task-query')) {
    permissions.add('collection-query.task-query.view');
  }

  if (hasUrl('/case-manager/task-reassign')) {
    permissions.add('case-manager.task-reassign.execute');
  }

  if (hasUrl('/case-manager/case-entrust-setting')) {
    permissions.add('case-manager.case-entrust-setting.execute');
  }

  if (hasUrl('/case-manager/agent-outsource-cases')) {
    permissions.add('case-manager.agent-outsource-cases.execute');
  }

  if (hasUrl('/case-manager/collection-tasks', '/case-manager/case-entrust-handling')) {
    permissions.add('case-manager.collection-tasks.execute');
  }

  if (hasUrl('/case-manager/task-reminder')) {
    permissions.add('case-manager.task-reminder.execute');
  }

  if (hasUrl('/message-notice/message-manage')) {
    permissions.add('message-notice.message-manage.execute');
  }

  if (hasUrl('/message-notice/notice-manage')) {
    permissions.add('message-notice.notice-manage.execute');
  }

  if (hasUrl('/rule-manager/rule-query')) {
    permissions.add('rule-manager.rule-query.view');
  }

  if (hasUrl('/rule-manager/rule-maintain')) {
    permissions.add('rule-manager.rule-maintain.execute');
  }

  if (hasUrl('/rule-manager/rule-approve')) {
    permissions.add('rule-manager.rule-approve.execute');
  }

  if (hasUrl('/rule-manager/sms-rule')) {
    permissions.add('rule-manager.sms-rule.execute');
  }

  if (hasUrl('/rule-manager/letter-rule')) {
    permissions.add('rule-manager.letter-rule.execute');
  }

  if (hasUrl('/case-manager/parallel-records')) {
    permissions.add('case-manager.parallel-records.view');
  }

  if (hasUrl('/case-manager/mandatory-coll/create')) {
    permissions.add('case-manager.mandatory-coll.create.execute');
  }

  if (hasUrl('/case-manager/mandatory-coll/manage')) {
    permissions.add('case-manager.mandatory-coll.manage.view');
    permissions.add('case-manager.mandatory-coll.manage.execute');
  }

  if (hasUrl('/case-manager/sensitive-info-approval')) {
    permissions.add('case-manager.sensitive-info-approval.view');
    permissions.add('case-manager.sensitive-info-approval.manage');
  }

  if (hasUrl('/system/user')) {
    permissions.add('system.user.view');
    permissions.add('system.user.manage');
  }

  if (hasUrl('/system/position')) {
    permissions.add('system.position.view');
    permissions.add('system.position.manage');
  }

  if (hasUrl('/system/role-manager')) {
    permissions.add('system.role.view');
    permissions.add('system.role.manage');
  }

  if (hasUrl('/system/category-position')) {
    permissions.add('system.category-position.view');
    permissions.add('system.category-position.manage');
  }

  if (hasUrl('/system-admin/model-type')) {
    permissions.add('system-admin.model-type.view');
    permissions.add('system-admin.model-type.manage');
  }

  if (hasUrl('/system-admin/model')) {
    permissions.add('system-admin.model.view');
    permissions.add('system-admin.model.manage');
  }

  if (hasUrl('/system-admin/system-param')) {
    permissions.add('system-admin.system-param.view');
    permissions.add('system-admin.system-param.manage');
  }

  if (hasUrl('/biz-parameters/portfolio-rate')) {
    permissions.add('biz-parameters.portfolio-rate.view');
    permissions.add('biz-parameters.portfolio-rate.manage');
  }

  if (hasUrl('/biz-parameters/agent-rate')) {
    permissions.add('biz-parameters.agent-rate.view');
    permissions.add('biz-parameters.agent-rate.manage');
  }

  if (hasUrl('/biz-parameters/prepayment-charge-percentage-rule')) {
    permissions.add('biz-parameters.prepayment-charge-percentage-rule.view');
    permissions.add('biz-parameters.prepayment-charge-percentage-rule.manage');
  }

  if (hasUrl('/biz-parameters/cs-user-area')) {
    permissions.add('biz-parameters.cs-user-area.view');
    permissions.add('biz-parameters.cs-user-area.manage');
  }

  if (hasUrl('/biz-parameters/case-type')) {
    permissions.add('biz-parameters.case-type.view');
    permissions.add('biz-parameters.case-type.manage');
  }

  if (hasUrl('/biz-parameters/collection-code')) {
    permissions.add('biz-parameters.collection-code.view');
    permissions.add('biz-parameters.collection-code.manage');
  }

  if (hasUrl('/biz-parameters/outbound-phone')) {
    permissions.add('biz-parameters.outbound-phone.view');
    permissions.add('biz-parameters.outbound-phone.manage');
  }

  if (hasUrl('/biz-parameters/account-event-code')) {
    permissions.add('biz-parameters.account-event-code.view');
    permissions.add('biz-parameters.account-event-code.manage');
  }

  if (hasUrl('/biz-parameters/user-agent')) {
    permissions.add('biz-parameters.user-agent.view');
    permissions.add('biz-parameters.user-agent.manage');
  }

  if (hasUrl('/biz-parameters/system-entity-manage')) {
    permissions.add('biz-parameters.system-entity-manage.view');
    permissions.add('biz-parameters.system-entity-manage.manage');
  }

  if (hasUrl('/biz-parameters/collection-que-define')) {
    permissions.add('biz-parameters.task-category.view');
    permissions.add('biz-parameters.task-category.manage');
  }

  if (hasUrl('/biz-parameters/operation-link')) {
    permissions.add('biz-parameters.operation-link.view');
    permissions.add('biz-parameters.operation-link.manage');
  }

  if (hasUrl('/biz-parameters/tab-page-link')) {
    permissions.add('biz-parameters.tab-page-link.view');
    permissions.add('biz-parameters.tab-page-link.manage');
  }

  if (hasUrl('/template-management/channel-template-auth')) {
    permissions.add('template-management.channel-template-auth.view');
    permissions.add('template-management.channel-template-auth.manage');
  }

  if (hasUrl('/template-management/sms-template')) {
    permissions.add('template-management.sms-template.view');
    permissions.add('template-management.sms-template.manage');
  }

  if (hasUrl('/template-management/script-management')) {
    permissions.add('template-management.script-management.view');
    permissions.add('template-management.script-management.manage');
  }

  if (hasUrl('/system-admin/maintain-history')) {
    permissions.add('system-admin.maintain-history.view');
  }

  if (hasUrl('/system-admin/terminal-user')) {
    permissions.add('system-admin.terminal-user.view');
    permissions.add('system-admin.terminal-user.manage');
  }

  if (hasUrl('/system-admin/sensitive-operation')) {
    permissions.add('system-admin.sensitive-operation.view');
  }

  if (hasUrl('/system/logon-his')) {
    permissions.add('system.logon-his.view');
  }

  if (hasUrl('/system/sms-record')) {
    permissions.add('system.sms-record.view');
  }

  if (hasUrl('/system/field-city')) {
    permissions.add('system.field-city.view');
    permissions.add('system.field-city.manage');
  }

  if (hasUrl('/system/controller-city')) {
    permissions.add('system.controller-city.view');
    permissions.add('system.controller-city.manage');
  }

  if (hasUrl('/outsource/assign-batch')) {
    permissions.add('outsource.assign-batch.view');
    permissions.add('outsource.assign-batch.manage');
  }
  if (hasUrl('/outsource/case-defer')) {
    permissions.add('outsource.case-defer.view');
    permissions.add('outsource.case-defer.manage');
  }
  if (hasUrl('/outsource/case-quit')) {
    permissions.add('outsource.case-quit.view');
    permissions.add('outsource.case-quit.manage');
  }
  if (hasUrl('/outsource/case-transmit')) {
    permissions.add('outsource.case-transmit.view');
    permissions.add('outsource.case-transmit.manage');
  }
  if (hasUrl('/outsource/amount-type-modify')) {
    permissions.add('outsource.amount-type-modify.view');
    permissions.add('outsource.amount-type-modify.manage');
  }
  if (hasUrl('/outsource/collection-action-import')) {
    permissions.add('outsource.collection-action-import.view');
    permissions.add('outsource.collection-action-import.manage');
  }
  if (hasUrl('/outsource/case-export')) {
    permissions.add('outsource.case-export.view');
    permissions.add('outsource.case-export.manage');
  }
  if (hasUrl('/outsource/agent-info')) {
    permissions.add('outsource.agent-info.view');
    permissions.add('outsource.agent-info.manage');
  }
  if (hasUrl('/outsource/agent-commission-info')) {
    permissions.add('outsource.agent-commission-info.view');
    permissions.add('outsource.agent-commission-info.manage');
  }
  if (hasUrl('/outsource/commission-invoice')) {
    permissions.add('outsource.commission-invoice.view');
    permissions.add('outsource.commission-invoice.manage');
  }
  if (hasUrl('/outsource/commission-rate')) {
    permissions.add('outsource.commission-rate.view');
    permissions.add('outsource.commission-rate.manage');
  }
  if (hasUrl('/outsource/auto-assign-rules')) {
    permissions.add('outsource.auto-assign-rules.view');
    permissions.add('outsource.auto-assign-rules.manage');
  }
  if (hasUrl('/outsource/auto-assign-logs')) {
    permissions.add('outsource.auto-assign-logs.view');
    permissions.add('outsource.auto-assign-logs.manage');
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

    if (!window.crypto?.subtle) {
      throw new Error('当前浏览器不支持 Web Crypto，无法完成加密登录');
    }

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

    const result = unwrapResponse(
      await request<ApiEnvelope<QuietLoginResponse>>('/login/quiet-logon', {
        method: 'POST',
        skipErrorHandler: true,
        data: {
          userName: await encryptField(credentials.username),
          password: await encryptField(credentials.password),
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
