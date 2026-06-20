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
  const hasExactUrl = (...patterns: string[]) =>
    urls.some((item) => patterns.some((pattern) => item === pattern));

  if (hasUrl('/collection-query/task-query', '/default/collection-query/task-query')) {
    permissions.add('collection-query.task-query.view');
  }

  if (hasUrl('/case-manager/task-reassign', '/default/case-manager/task-reassign')) {
    permissions.add('case-manager.task-reassign.execute');
  }

  if (
    hasUrl(
      '/case-manager/case-entrust-setting',
      '/default/case-manager/case-entrust-setting',
      'base/entrustment/entrustmentQuery.jsp',
    )
  ) {
    permissions.add('case-manager.case-entrust-setting.execute');
  }

  if (
    hasUrl(
      '/case-manager/agent-outsource-cases',
      '/default/case-manager/agent-outsource-cases',
      'collection/agent/cs/caselist.jsp',
    )
  ) {
    permissions.add('case-manager.agent-outsource-cases.execute');
  }

  if (
    hasUrl(
      '/case-manager/collection-tasks',
      '/default/case-manager/collection-tasks',
      '/case-manager/case-entrust-handling',
      '/default/case-manager/case-entrust-handling',
      'base/task/tasklist.jsp',
    )
  ) {
    permissions.add('case-manager.collection-tasks.execute');
  }

  if (
    hasUrl(
      '/case-manager/task-reminder',
      '/default/case-manager/task-reminder',
      'collection/remind/remindInfoList.jsp',
    )
  ) {
    permissions.add('case-manager.task-reminder.execute');
  }

  if (
    hasUrl(
      '/case-manager/parallel-records',
      '/default/case-manager/parallel-records',
      'base/task/parallelRecords.jsp',
    )
  ) {
    permissions.add('case-manager.parallel-records.view');
  }

  if (
    hasUrl(
      '/case-manager/mandatory-coll/create',
      '/default/case-manager/mandatory-coll/create',
      'base/mandatoryColl/contractquery.jsp',
    )
  ) {
    permissions.add('case-manager.mandatory-coll.create.execute');
  }

  if (
    hasUrl(
      '/case-manager/mandatory-coll/manage',
      '/default/case-manager/mandatory-coll/manage',
      'base/mandatoryColl/mandatoryContractList.jsp',
    )
  ) {
    permissions.add('case-manager.mandatory-coll.manage.view');
    permissions.add('case-manager.mandatory-coll.manage.execute');
  }

  if (hasUrl('/system/user', '/default/system/user')) {
    permissions.add('system.user.view');
    permissions.add('system.user.manage');
  }

  if (hasUrl('/system/position', '/default/system/position')) {
    permissions.add('system.position.view');
    permissions.add('system.position.manage');
  }

  if (hasUrl('/system/role-manager', '/default/system/role-manager')) {
    permissions.add('system.role.view');
    permissions.add('system.role.manage');
  }

  if (
    hasUrl(
      '/system/category-position',
      '/default/system/category-position',
      'base/categoryposition/categorylist.jsp',
    )
  ) {
    permissions.add('system.category-position.view');
    permissions.add('system.category-position.manage');
  }

  if (hasUrl('/system-admin/model-type', '/default/system-admin/model-type')) {
    permissions.add('system-admin.model-type.view');
    permissions.add('system-admin.model-type.manage');
  }

  if (hasUrl('/system-admin/model', '/default/system-admin/model')) {
    permissions.add('system-admin.model.view');
    permissions.add('system-admin.model.manage');
  }

  if (hasUrl('/system-admin/system-param', '/default/system-admin/system-param')) {
    permissions.add('system-admin.system-param.view');
    permissions.add('system-admin.system-param.manage');
  }

  if (
    hasUrl(
      '/biz-parameters/portfolio-rate',
      '/default/biz-parameters/portfolio-rate',
      'base/portfolioReview/portfolioRate.jsp',
    )
  ) {
    permissions.add('biz-parameters.portfolio-rate.view');
    permissions.add('biz-parameters.portfolio-rate.manage');
  }

  if (
    hasUrl(
      '/biz-parameters/agent-rate',
      '/default/biz-parameters/agent-rate',
      'base/agentrate/agentratelist.jsp',
    )
  ) {
    permissions.add('biz-parameters.agent-rate.view');
    permissions.add('biz-parameters.agent-rate.manage');
  }

  if (
    hasUrl(
      '/biz-parameters/prepayment-charge-percentage-rule',
      '/default/biz-parameters/prepayment-charge-percentage-rule',
      'base/etconfig/etconfiglist.jsp',
    )
  ) {
    permissions.add('biz-parameters.prepayment-charge-percentage-rule.view');
    permissions.add('biz-parameters.prepayment-charge-percentage-rule.manage');
  }

  if (
    hasUrl(
      '/biz-parameters/cs-user-area',
      '/default/biz-parameters/cs-user-area',
      'base/csuserarea/csarealist.jsp',
    )
  ) {
    permissions.add('biz-parameters.cs-user-area.view');
    permissions.add('biz-parameters.cs-user-area.manage');
  }

  if (
    hasUrl(
      '/biz-parameters/case-type',
      '/default/biz-parameters/case-type',
      'base/casetype/casetypelist.jsp',
    )
  ) {
    permissions.add('biz-parameters.case-type.view');
    permissions.add('biz-parameters.case-type.manage');
  }

  if (
    hasUrl(
      '/biz-parameters/collection-code',
      '/default/biz-parameters/collection-code',
      'base/collectioncode/collectioncodelist.jsp',
    )
  ) {
    permissions.add('biz-parameters.collection-code.view');
    permissions.add('biz-parameters.collection-code.manage');
  }

  if (
    hasUrl(
      '/biz-parameters/outbound-phone',
      '/default/biz-parameters/outbound-phone',
      'base/agentPhone/agentPhonelists.jsp',
    )
  ) {
    permissions.add('biz-parameters.outbound-phone.view');
    permissions.add('biz-parameters.outbound-phone.manage');
  }

  if (
    hasUrl(
      '/biz-parameters/account-event-code',
      '/default/biz-parameters/account-event-code',
      'base/acoountEventCode/accEventCodelists.jsp',
    )
  ) {
    permissions.add('biz-parameters.account-event-code.view');
    permissions.add('biz-parameters.account-event-code.manage');
  }

  if (
    hasUrl(
      '/biz-parameters/system-entity-manage',
      '/default/biz-parameters/system-entity-manage',
      'base/systemcode/syatem_entity_manage.jsp',
    )
  ) {
    permissions.add('biz-parameters.system-entity-manage.view');
    permissions.add('biz-parameters.system-entity-manage.manage');
  }

  if (
    hasUrl(
      '/biz-parameters/collection-que-define',
      '/default/biz-parameters/collection-que-define',
      'base/taskcategory/taskcategorylist.jsp',
    )
  ) {
    permissions.add('biz-parameters.task-category.view');
    permissions.add('biz-parameters.task-category.manage');
  }

  if (
    hasUrl(
      '/biz-parameters/operation-link',
      '/default/biz-parameters/operation-link',
      'base/operateTab/operatelinklist.jsp',
    )
  ) {
    permissions.add('biz-parameters.operation-link.view');
    permissions.add('biz-parameters.operation-link.manage');
  }

  if (
    hasUrl(
      '/biz-parameters/tab-page-link',
      '/default/biz-parameters/tab-page-link',
      'base/operateTab/tabPageLinkList.jsp',
    )
  ) {
    permissions.add('biz-parameters.tab-page-link.view');
    permissions.add('biz-parameters.tab-page-link.manage');
  }

  if (
    hasUrl(
      '/template-management/channel-template-auth',
      '/default/template-management/channel-template-auth',
      'base/channel/tmptasktypeauthlist.jsp',
    )
  ) {
    permissions.add('template-management.channel-template-auth.view');
    permissions.add('template-management.channel-template-auth.manage');
  }

  if (
    hasUrl('/template-management/sms-template', '/default/template-management/sms-template') ||
    hasExactUrl(
      'base/templatemg/templatemglist.jsp?objectName=TemplateMG&objectEvent=Query&contentType=1003',
    )
  ) {
    permissions.add('template-management.sms-template.view');
    permissions.add('template-management.sms-template.manage');
  }

  if (
    hasUrl(
      '/template-management/script-management',
      '/default/template-management/script-management',
    ) ||
    hasExactUrl(
      'base/templatemg/templatemglist.jsp?objectName=TemplateMG&objectEvent=Query&contentType=1004',
    )
  ) {
    permissions.add('template-management.script-management.view');
    permissions.add('template-management.script-management.manage');
  }

  if (
    hasUrl(
      '/system-admin/maintain-history',
      '/default/system-admin/maintain-history',
      'base/log/maintainHistory.jsp',
    )
  ) {
    permissions.add('system-admin.maintain-history.view');
  }

  if (
    hasUrl('/system-admin/terminal-user', '/default/system-admin/terminal-user')
  ) {
    permissions.add('system-admin.terminal-user.view');
    permissions.add('system-admin.terminal-user.manage');
  }

  if (
    hasUrl(
      '/system-admin/sensitive-operation',
      '/default/system-admin/sensitive-operation',
    )
  ) {
    permissions.add('system-admin.sensitive-operation.view');
  }

  if (hasUrl('/system/logon-his', '/default/system/logon-his')) {
    permissions.add('system.logon-his.view');
  }

  if (
    hasUrl(
      '/system/field-city',
      '/default/system/field-city',
      'base/fieldcity/citylist.jsp',
    )
  ) {
    permissions.add('system.field-city.view');
    permissions.add('system.field-city.manage');
  }

  if (
    hasUrl(
      '/system/controller-city',
      '/default/system/controller-city',
      'base/controllercity/citylist.jsp',
    )
  ) {
    permissions.add('system.controller-city.view');
    permissions.add('system.controller-city.manage');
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
