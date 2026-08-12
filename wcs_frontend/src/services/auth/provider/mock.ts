import type {
  AuthProvider,
  AuthSession,
  ChangePasswordPayload,
  CurrentUserContext,
  LoginCredentials,
  PositionSummary,
  WcsCurrentUser,
} from '../types';

type MockUserRecord = {
  password: string;
  user: WcsCurrentUser;
  positions: PositionSummary[];
  businessDate: string;
};

const USER_STORAGE_KEY = 'wcs.react.mock-users';

const defaultMockUsers: Record<string, MockUserRecord> = {
  admin: {
    password: 'admin123',
    user: {
      id: 'u-admin',
      username: 'admin',
      name: '系统管理员',
      roles: ['admin'],
      permissions: [
        'collection-query.task-query.view',
        'collection-query.contract-query.view',
        'collection-query.case-query.view',
        'collection-query.litigation-query.view',
        'case-manager.collection-tasks.execute',
        'case-manager.agent-outsource-cases.execute',
        'case-manager.parallel-records.view',
        'case-manager.mandatory-coll.create.execute',
        'case-manager.mandatory-coll.manage.view',
        'case-manager.mandatory-coll.manage.execute',
        'case-manager.sensitive-info-approval.view',
        'case-manager.sensitive-info-approval.manage',
        'case-manager.task-reassign.execute',
        'message-notice.message-manage.execute',
        'message-notice.notice-manage.execute',
        'rule-manager.rule-query.view',
        'rule-manager.rule-maintain.execute',
        'rule-manager.rule-approve.execute',
        'rule-manager.sms-rule.execute',
        'rule-manager.letter-rule.execute',
      ],
    },
    positions: [
      {
        positionId: 'P-ADMIN',
        positionName: '系统管理员岗',
        positionNameEn: 'System Admin',
      },
      {
        positionId: 'P-OPS',
        positionName: '运营主管岗',
        positionNameEn: 'Operations Lead',
      },
    ],
    businessDate: '2026-06-16',
  },
  collector: {
    password: '123456',
    user: {
      id: 'u-collector',
      username: 'collector',
      name: '催收专员',
      roles: ['collector'],
      permissions: [
        'collection-query.task-query.view',
        'collection-query.contract-query.view',
        'collection-query.case-query.view',
        'collection-query.litigation-query.view',
      ],
    },
    positions: [
      {
        positionId: 'P-COLLECTOR',
        positionName: '催收专员岗',
        positionNameEn: 'Collector',
      },
    ],
    businessDate: '2026-06-16',
  },
};

const canUseStorage = () => typeof window !== 'undefined';

const readMockUsers = (): Record<string, MockUserRecord> => {
  if (!canUseStorage()) {
    return defaultMockUsers;
  }

  const raw = window.localStorage.getItem(USER_STORAGE_KEY);
  if (!raw) {
    window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(defaultMockUsers));
    return defaultMockUsers;
  }

  try {
    return JSON.parse(raw) as Record<string, MockUserRecord>;
  } catch {
    window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(defaultMockUsers));
    return defaultMockUsers;
  }
};

const saveMockUsers = (users: Record<string, MockUserRecord>) => {
  if (!canUseStorage()) {
    return;
  }

  window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(users));
};

const getPermissionSet = (username: string) =>
  username === 'admin'
    ? [
        'collection-query.task-query.view',
        'collection-query.contract-query.view',
        'collection-query.case-query.view',
        'collection-query.litigation-query.view',
        'case-manager.collection-tasks.execute',
        'case-manager.agent-outsource-cases.execute',
        'case-manager.parallel-records.view',
        'case-manager.mandatory-coll.create.execute',
        'case-manager.mandatory-coll.manage.view',
        'case-manager.mandatory-coll.manage.execute',
        'case-manager.sensitive-info-approval.view',
        'case-manager.sensitive-info-approval.manage',
        'case-manager.task-reassign.execute',
        'system.user.view',
        'system.user.manage',
        'system.position.view',
        'system.position.manage',
        'system.role.view',
        'system.role.manage',
        'system.category-position.view',
        'system.category-position.manage',
        'system-admin.model-type.view',
        'system-admin.model-type.manage',
        'system-admin.model.view',
        'system-admin.model.manage',
        'system-admin.system-param.view',
        'system-admin.system-param.manage',
        'biz-parameters.portfolio-rate.view',
        'biz-parameters.portfolio-rate.manage',
        'biz-parameters.agent-rate.view',
        'biz-parameters.agent-rate.manage',
        'biz-parameters.prepayment-charge-percentage-rule.view',
        'biz-parameters.prepayment-charge-percentage-rule.manage',
        'biz-parameters.cs-user-area.view',
        'biz-parameters.cs-user-area.manage',
        'biz-parameters.case-type.view',
        'biz-parameters.case-type.manage',
        'biz-parameters.collection-code.view',
        'biz-parameters.collection-code.manage',
        'biz-parameters.outbound-phone.view',
        'biz-parameters.outbound-phone.manage',
        'biz-parameters.account-event-code.view',
        'biz-parameters.account-event-code.manage',
        'biz-parameters.user-agent.view',
        'biz-parameters.user-agent.manage',
        'biz-parameters.system-entity-manage.view',
        'biz-parameters.system-entity-manage.manage',
        'biz-parameters.task-category.view',
        'biz-parameters.task-category.manage',
        'biz-parameters.operation-link.view',
        'biz-parameters.operation-link.manage',
        'biz-parameters.tab-page-link.view',
        'biz-parameters.tab-page-link.manage',
        'template-management.channel-template-auth.view',
        'template-management.channel-template-auth.manage',
        'template-management.sms-template.view',
        'template-management.sms-template.manage',
        'template-management.script-management.view',
        'template-management.script-management.manage',
        'system.field-city.view',
        'system.field-city.manage',
        'system.controller-city.view',
        'system.controller-city.manage',
        'system-admin.maintain-history.view',
        'system-admin.terminal-user.view',
        'system-admin.terminal-user.manage',
        'system-admin.sensitive-operation.view',
        'system.logon-his.view',
        'system.sms-record.view',
      ]
    : [
        'collection-query.task-query.view',
        'collection-query.contract-query.view',
        'collection-query.case-query.view',
        'collection-query.litigation-query.view',
      ];

const toContext = (
  username: string,
  session: AuthSession,
  record: MockUserRecord,
): CurrentUserContext => {
  const permissions = getPermissionSet(username);
  const currentPosition =
    record.positions.find((item) => item.positionId === session.positionId) ??
    record.positions[0];
  const roles = permissions.includes('case-manager.task-reassign.execute')
    ? ['admin']
    : ['collector'];

  return {
    currentUser: {
      ...record.user,
      roles,
      permissions,
    },
    positions: record.positions,
    currentPosition,
    businessDate: record.businessDate,
    permissions,
  };
};

const mockProvider: AuthProvider = {
  async login(credentials: LoginCredentials) {
    const username = credentials.username.trim().toLowerCase();
    const users = readMockUsers();
    const record = users[username];

    if (!record || record.password !== credentials.password) {
      throw new Error('用户名或密码错误');
    }

    const context = toContext(
      username,
      {
        token: `mock-token-${record.user.id}`,
        userId: record.user.id,
        positionId: record.positions[0]?.positionId ?? 'P-DEFAULT',
        permissions: record.user.permissions,
      },
      record,
    );

    return {
      token: `mock-token-${record.user.id}`,
      userId: record.user.id,
      positionId: context.currentPosition?.positionId ?? 'P-DEFAULT',
      currentUser: context.currentUser,
      positions: context.positions,
      currentPosition: context.currentPosition,
      businessDate: context.businessDate,
      permissions: context.permissions,
    };
  },

  async logout() {},

  async fetchCurrentUserContext(session) {
    const users = readMockUsers();
    const username = session.currentUser?.username ?? 'admin';
    const record = users[username];
    if (!record) {
      throw new Error('当前会话已失效，请重新登录');
    }

    return toContext(username, session, record);
  },

  async changePassword(session, payload: ChangePasswordPayload) {
    const users = readMockUsers();
    const username = session.currentUser?.username ?? '';
    const record = users[username];

    if (!record) {
      throw new Error('当前用户不存在');
    }

    if (record.password !== payload.oldPassword) {
      throw new Error('原密码错误');
    }

    users[username] = {
      ...record,
      password: payload.newPassword,
    };
    saveMockUsers(users);
  },

  async fetchPositions(session) {
    const context = await this.fetchCurrentUserContext(session);
    return context.positions;
  },

  async switchPosition(session, positionId) {
    const context = await this.fetchCurrentUserContext({
      ...session,
      positionId,
    });

    const permissions =
      positionId === 'P-OPS'
        ? [
            'collection-query.task-query.view',
            'collection-query.contract-query.view',
            'collection-query.case-query.view',
            'collection-query.litigation-query.view',
          ]
        : context.permissions;

    return {
      ...context,
      currentUser: {
        ...context.currentUser,
        permissions,
        roles: permissions.includes('case-manager.task-reassign.execute')
          ? ['admin']
          : ['collector'],
      },
      permissions,
    };
  },
};

export default mockProvider;
