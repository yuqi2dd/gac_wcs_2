import type { Settings as LayoutSettings } from '@ant-design/pro-components';
import {
  ProConfigProvider,
  SettingDrawer,
  createIntl,
} from '@ant-design/pro-components';
import type { RequestConfig, RunTimeLayoutConfig } from '@umijs/max';
import { history, Link } from '@umijs/max';
import { App as AntdApp, ConfigProvider, Watermark } from 'antd';
import enUS from 'antd/locale/en_US';
import zhCN from 'antd/locale/zh_CN';
import React from 'react';
import { I18nextProvider, useTranslation } from 'react-i18next';
import {
  AppTabsLayout,
  AvatarDropdown,
  collectOpenKeys,
  ErrorBoundary,
  filterMenuByKeyword,
  Footer,
  HeaderStatus,
  LangDropdown,
  MenuSearch,
  OfflineBanner,
  PositionDropdown,
} from '@/components';
import { getProLocaleMessages, i18n } from '@/locales';
import {
  clearSession,
  fetchCurrentUserContext,
  getCurrentSession,
  type PositionSummary,
  type WcsCurrentUser,
} from '@/services/auth';
import {
  fromLayoutSettings,
  getStoredPreferences,
  savePreferences,
  toLayoutSettings,
} from '@/services/auth/preferences';
import defaultSettings from '../config/defaultSettings';
import { errorConfig } from './requestErrorConfig';

const loginPath = '/user/login';

type AppInitialState = {
  settings?: Partial<LayoutSettings>;
  currentUser?: WcsCurrentUser;
  positions?: PositionSummary[];
  currentPosition?: PositionSummary;
  businessDate?: string;
  permissions?: string[];
  locale?: string;
  fetchUserInfo?: () => Promise<WcsCurrentUser | undefined>;
  settingDrawerOpen?: boolean;
  menuSearchKeyword?: string;
  menuSearchOpenKeys?: string[];
};

/** menuDataRender 产出的完整菜单，供搜索时计算 openKeys */
let latestTranslatedMenus: any[] = [];

const resolveInitialSettings = (): Partial<LayoutSettings> => ({
  ...(defaultSettings as Partial<LayoutSettings>),
  ...toLayoutSettings(getStoredPreferences()),
});

const redirectToLogin = () => {
  const { pathname, search, hash } = history.location;
  history.replace(
    `${loginPath}?redirect=${encodeURIComponent(pathname + search + hash)}`,
  );
};

const translateMenuData = (menuData: any[]): any[] =>
  menuData.map((item) => ({
    ...item,
    name: item.name ? i18n.t(String(item.name)) : item.name,
    children: item.children ? translateMenuData(item.children) : item.children,
  }));

/**
 * 消息管理为登录后基础能力：无菜单权限也可从顶栏进入页面查看。
 * 侧栏仅在拥有 message-manage.execute 时展示「消息管理」菜单项。
 */
const filterMessageNoticeMenu = (
  menuData: any[],
  permissions: string[] = [],
): any[] => {
  const canShowMessageMenu = permissions.includes(
    'message-notice.message-manage.execute',
  );
  const canShowNoticeMenu = permissions.includes(
    'message-notice.notice-manage.execute',
  );

  return menuData
    .map((item) => {
      if (item.path !== '/message-notice') {
        return item;
      }
      const children = (item.children ?? []).filter((child: any) => {
        if (child.path === '/message-notice/message-manage') {
          return canShowMessageMenu;
        }
        if (child.path === '/message-notice/notice-manage') {
          return canShowNoticeMenu;
        }
        // 保留 redirect 等非菜单叶子
        return !child.path || child.redirect;
      });
      const visibleChildren = children.filter(
        (child: any) => child.name && !child.redirect && !child.hideInMenu,
      );
      if (visibleChildren.length === 0) {
        return null;
      }
      return { ...item, children };
    })
    .filter(Boolean);
};

const buildWatermarkContent = (state?: AppInitialState) => {
  const userName = state?.currentUser?.name || state?.currentUser?.username;
  const positionName = state?.currentPosition?.positionName;
  const businessDate = state?.businessDate;

  return [userName, positionName, businessDate].filter(Boolean).join(' / ');
};

export async function getInitialState(): Promise<AppInitialState> {
  const fetchUserInfo = async () => getCurrentSession()?.currentUser;
  const { pathname } = history.location;
  const preferences = getStoredPreferences();
  const baseState: AppInitialState = {
    fetchUserInfo,
    settings: resolveInitialSettings(),
    locale: preferences.locale ?? 'zh-CN',
    settingDrawerOpen: false,
  };

  if (pathname === loginPath) {
    return baseState;
  }

  const session = getCurrentSession();
  if (!session) {
    redirectToLogin();
    return baseState;
  }

  try {
    const context = await fetchCurrentUserContext();
    return {
      ...baseState,
      currentUser: context.currentUser,
      currentPosition: context.currentPosition,
      positions: context.positions,
      businessDate: context.businessDate,
      permissions: context.permissions,
    };
  } catch {
    clearSession();
    redirectToLogin();
    return baseState;
  }
}

export const layout: RunTimeLayoutConfig = ({
  initialState,
  setInitialState,
}) => {
  const menuSearchKeyword = initialState?.menuSearchKeyword ?? '';
  const isMenuSearching = menuSearchKeyword.trim().length > 0;

  return {
    menuDataRender: (menuData) => {
      const translated = translateMenuData(
        filterMessageNoticeMenu(
          menuData,
          initialState?.permissions ?? initialState?.currentUser?.permissions,
        ),
      );
      latestTranslatedMenus = translated;
      return translated;
    },
    menuItemRender: (item, dom) =>
      item.path ? (
        <Link to={item.path} prefetch>
          {dom}
        </Link>
      ) : (
        dom
      ),
    actionsRender: () => [
      <HeaderStatus key="status" />,
      <div key="position" style={{ marginInlineStart: 20 }}>
        <PositionDropdown />
      </div>,
      <div key="user" style={{ marginInlineStart: 20 }}>
        <AvatarDropdown />
      </div>,
      <div key="lang" style={{ marginInlineStart: 20 }}>
        <LangDropdown />
      </div>,
    ],
    avatarProps: false,
    footerRender: () => <Footer />,
    onPageChange: () => {
      const { pathname } = history.location;
      if (pathname === loginPath) {
        return;
      }

      if (!initialState?.currentUser && !getCurrentSession()) {
        redirectToLogin();
      }
    },
    bgLayoutImgList: [],
    links: [],
    ErrorBoundary,
    menuHeaderRender: undefined,
    childrenRender: (children) => {
      const { pathname } = history.location;
      const watermarkContent = buildWatermarkContent(initialState);
      const shouldShowWatermark =
        Boolean(initialState?.currentUser) &&
        Boolean(watermarkContent) &&
        !pathname.startsWith('/user') &&
        !pathname.startsWith('/exception');

      const content = (
        <>
          <AppTabsLayout>{children}</AppTabsLayout>
          <SettingDrawer
            disableUrlParams
            enableDarkTheme
            collapse={initialState?.settingDrawerOpen}
            onCollapseChange={(open) => {
              setInitialState((state) => ({
                ...state,
                settingDrawerOpen: open,
              }));
            }}
            settings={initialState?.settings}
            onSettingChange={(settings) => {
              const locale = initialState?.locale ?? 'zh-CN';
              savePreferences(fromLayoutSettings(settings, locale));
              setInitialState((state) => ({
                ...state,
                settings,
              }));
            }}
          />
        </>
      );

      if (!shouldShowWatermark) {
        return content;
      }

      return (
        <Watermark
          content={watermarkContent}
          gap={[160, 160]}
          offset={[24, 24]}
          font={{
            color: 'rgba(0, 0, 0, 0.12)',
            fontSize: 15,
          }}
        >
          {content}
        </Watermark>
      );
    },
    ...initialState?.settings,
    // 搜索相关配置放在 settings 之后，避免被 SettingDrawer 偏好覆盖
    menuExtraRender: (props) => (
      <MenuSearch
        collapsed={props.collapsed}
        value={menuSearchKeyword}
        onChange={(value) => {
          setInitialState((state) => ({
            ...state,
            menuSearchKeyword: value,
            menuSearchOpenKeys: undefined,
          }));
        }}
      />
    ),
    postMenuData: (menuData) =>
      filterMenuByKeyword(menuData ?? [], menuSearchKeyword),
    ...(isMenuSearching
      ? {
          openKeys:
            initialState?.menuSearchOpenKeys ??
            collectOpenKeys(
              filterMenuByKeyword(latestTranslatedMenus, menuSearchKeyword),
            ),
          onOpenChange: (keys: false | string[] | undefined) => {
            setInitialState((state) => ({
              ...state,
              menuSearchOpenKeys: keys ? [...keys] : [],
            }));
          },
        }
      : {}),
  };
};

export const request: RequestConfig = {
  baseURL:
    typeof window === 'undefined' ? '' : (window.__WCS_ENV__?.apiBaseUrl ?? ''),
  ...errorConfig,
} as RequestConfig;

const RuntimeProviders: React.FC<{ children: React.ReactNode }> = ({
  children,
}) => {
  const { i18n: runtimeI18n } = useTranslation();
  const language = runtimeI18n.resolvedLanguage ?? 'zh-CN';
  const antdLocale = language === 'en-US' ? enUS : zhCN;
  const intl = createIntl(language, getProLocaleMessages(language));

  return (
    <ConfigProvider locale={antdLocale}>
      <ProConfigProvider intl={intl}>
        <AntdApp>
          <OfflineBanner />
          <ErrorBoundary>{children}</ErrorBoundary>
        </AntdApp>
      </ProConfigProvider>
    </ConfigProvider>
  );
};

export function rootContainer(container: React.ReactNode) {
  return (
    <I18nextProvider i18n={i18n}>
      <RuntimeProviders>{container}</RuntimeProviders>
    </I18nextProvider>
  );
}
