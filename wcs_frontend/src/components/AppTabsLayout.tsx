import { MoreOutlined } from '@ant-design/icons';
import { useLocation, useNavigate } from '@umijs/max';
import { Button, Dropdown, Tabs } from 'antd';
import { createStyles } from 'antd-style';
import { KeepAlive, useKeepAliveRef } from 'keepalive-for-react';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import routes from '../../config/routes';

type RouteItem = {
  path?: string;
  name?: string;
  component?: string;
  hideInMenu?: boolean;
  layout?: boolean;
  redirect?: string;
  routes?: RouteItem[];
};

type TabItem = {
  key: string;
  title: string;
  path: string;
  closable: boolean;
};

type MenuTabMeta = {
  key: string;
  title: string;
};

type ResolvedTab = MenuTabMeta & {
  path: string;
  closable: boolean;
};

const HOME_TAB_PATH = '/home/workbench';

const useStyles = createStyles(({ token, css }) => ({
  wrapper: css`
    min-height: 100%;
  `,
  tabs: css`
    margin: 0 0 12px;
    padding: 0 8px;
    background: ${token.colorBgContainer};
    border-radius: ${token.borderRadiusLG}px;
    box-shadow: ${token.boxShadowTertiary};

    :global(.ant-tabs-nav) {
      margin: 0;
    }

    :global(.ant-tabs-content-holder) {
      display: none;
    }
  `,
  content: css`
    min-height: calc(100vh - 200px);
  `,
  hiddenKeepAlive: css`
    display: none;
  `,
}));

const isTabEligibleRoute = (route: RouteItem) =>
  Boolean(route.path && route.name && route.component && !route.hideInMenu) &&
  !route.path?.startsWith('/user') &&
  !route.path?.startsWith('/exception') &&
  route.path !== '/account/settings';

const matchRoutePath = (routePath: string | undefined, pathname: string) => {
  if (!routePath) {
    return false;
  }

  const routeParts = routePath.split('/').filter(Boolean);
  const pathParts = pathname.split('/').filter(Boolean);
  if (routeParts.length !== pathParts.length) {
    return false;
  }

  return routeParts.every(
    (part, index) => part.startsWith(':') || part === pathParts[index],
  );
};

const getSearchTitle = (search: string) => {
  const title = new URLSearchParams(search).get('tabTitle');
  return title ? decodeURIComponent(title) : undefined;
};

const resolveTabByPath = (
  pathname: string,
  search: string,
  routeItems: RouteItem[],
  translate: (key: string) => string,
  inheritedTab?: MenuTabMeta,
): ResolvedTab | undefined => {
  for (const route of routeItems) {
    const currentTab = isTabEligibleRoute(route)
      ? {
          key: route.path!,
          title: translate(route.name!),
        }
      : inheritedTab;

    if (matchRoutePath(route.path, pathname)) {
      if (isTabEligibleRoute(route)) {
        return {
          ...currentTab!,
          title: getSearchTitle(search) ?? currentTab!.title,
          path: pathname + search,
          closable: route.path !== HOME_TAB_PATH,
        };
      }

      if (route.hideInMenu && route.name && route.component) {
        return {
          key: pathname,
          title: getSearchTitle(search) ?? translate(route.name),
          path: pathname + search,
          closable: pathname !== HOME_TAB_PATH,
        };
      }

      if (route.hideInMenu && currentTab) {
        return {
          ...currentTab,
          title: getSearchTitle(search) ?? currentTab.title,
          path: pathname + search,
          closable: currentTab.key !== HOME_TAB_PATH,
        };
      }
    }

    if (route.routes?.length) {
      const next = resolveTabByPath(
        pathname,
        search,
        route.routes,
        translate,
        currentTab,
      );
      if (next) {
        return next;
      }
    }
  }

  return undefined;
};

const collectEligibleTabs = (
  routeItems: RouteItem[],
  translate: (key: string) => string,
): MenuTabMeta[] =>
  routeItems.flatMap((route) => {
    const current = isTabEligibleRoute(route)
      ? [{ key: route.path!, title: translate(route.name!) }]
      : [];
    const children = route.routes?.length
      ? collectEligibleTabs(route.routes, translate)
      : [];
    return [...current, ...children];
  });

export const AppTabsLayout: React.FC<{ children: React.ReactNode }> = ({
  children,
}) => {
  const { styles } = useStyles();
  const location = useLocation();
  const navigate = useNavigate();
  const { t, i18n } = useTranslation();
  const aliveRef = useKeepAliveRef();
  const [tabs, setTabs] = useState<TabItem[]>([]);
  const [activeKey, setActiveKey] = useState<string>(HOME_TAB_PATH);

  const menuTabs = useMemo(
    () => collectEligibleTabs(routes as RouteItem[], t),
    [t, i18n.resolvedLanguage],
  );
  const menuTabTitleMap = useMemo(
    () => new Map(menuTabs.map((item) => [item.key, item.title])),
    [menuTabs],
  );
  const resolvedTab = useMemo(
    () => resolveTabByPath(location.pathname, location.search, routes as RouteItem[], t),
    [location.pathname, location.search, t, i18n.resolvedLanguage],
  );

  useEffect(() => {
    setTabs((prev) =>
      prev.map((item) => ({
        ...item,
        title: menuTabTitleMap.get(item.key) ?? item.title,
      })),
    );
  }, [menuTabTitleMap]);

  useEffect(() => {
    if (!resolvedTab) {
      return;
    }

    setActiveKey(resolvedTab.key);
    setTabs((prev) => {
      const homeTab: TabItem = {
        key: HOME_TAB_PATH,
        title: menuTabTitleMap.get(HOME_TAB_PATH) ?? t('催收工作台'),
        path: HOME_TAB_PATH,
        closable: false,
      };

      const mergedTabs = [
        ...(resolvedTab.key === HOME_TAB_PATH ? [] : [homeTab]),
        ...prev,
        {
          key: resolvedTab.key,
          title: resolvedTab.title,
          path: resolvedTab.path,
          closable: resolvedTab.closable,
        },
      ];

      return mergedTabs.reduce<TabItem[]>((result, item) => {
        const existingIndex = result.findIndex((tab) => tab.key === item.key);
        if (existingIndex >= 0) {
          result[existingIndex] = item;
          return result;
        }

        result.push(item);
        return result;
      }, []);
    });
  }, [resolvedTab, menuTabTitleMap, t]);

  const findTabIndex = (targetKey: string) =>
    tabs.findIndex((item) => item.key === targetKey);

  const refreshTab = async (targetKey?: string) => {
    const nextKey = targetKey ?? activeKey;
    if (!nextKey) {
      return;
    }

    setActiveKey(nextKey);
    await aliveRef.current?.refresh(nextKey);
  };

  const closeTab = async (targetKey: string) => {
    const targetIndex = findTabIndex(targetKey);
    if (targetIndex < 0) {
      return;
    }

    const targetTab = tabs[targetIndex];
    if (!targetTab.closable) {
      return;
    }

    const nextTabs = tabs.filter((item) => item.key !== targetKey);
    const nextActiveTab =
      activeKey === targetKey
        ? nextTabs[targetIndex] ?? nextTabs[targetIndex - 1]
        : tabs.find((item) => item.key === activeKey);

    setTabs(nextTabs);
    await aliveRef.current?.destroy(targetKey);

    if (activeKey === targetKey && nextActiveTab) {
      setActiveKey(nextActiveTab.key);
      navigate(nextActiveTab.path);
    }
  };

  const closeOtherTabs = async (targetKey?: string) => {
    const keepKey = targetKey ?? activeKey;
    const keepTabs = tabs.filter(
      (item) => item.key === HOME_TAB_PATH || item.key === keepKey,
    );
    const removedKeys = tabs
      .filter((item) => item.key !== HOME_TAB_PATH && item.key !== keepKey)
      .map((item) => item.key);

    setTabs(keepTabs);
    if (removedKeys.length) {
      await aliveRef.current?.destroy(removedKeys);
    }
  };

  const closeTabsByDirection = async (
    targetKey: string,
    direction: 'left' | 'right',
  ) => {
    const targetIndex = findTabIndex(targetKey);
    if (targetIndex < 0) {
      return;
    }

    const removedTabs = tabs.filter((item, index) => {
      if (!item.closable) {
        return false;
      }

      return direction === 'left' ? index < targetIndex : index > targetIndex;
    });

    if (!removedTabs.length) {
      return;
    }

    const removedKeys = removedTabs.map((item) => item.key);
    const nextTabs = tabs.filter((item) => !removedKeys.includes(item.key));
    const activeRemoved = removedKeys.includes(activeKey);
    const fallbackTab = tabs[targetIndex];

    setTabs(nextTabs);
    await aliveRef.current?.destroy(removedKeys);

    if (activeRemoved && fallbackTab) {
      setActiveKey(fallbackTab.key);
      navigate(fallbackTab.path);
    }
  };

  const currentTab = tabs.find((item) => item.key === activeKey);
  const isManagedTabPage = Boolean(resolvedTab);

  return (
    <div className={styles.wrapper}>
      {isManagedTabPage ? (
        <Tabs
          activeKey={activeKey}
          type="editable-card"
          hideAdd
          className={styles.tabs}
          items={tabs.map((item) => ({
            key: item.key,
            label: (
              <Dropdown
                trigger={['contextMenu']}
                menu={{
                  items: [
                    {
                      key: 'refresh',
                      label: t('刷新'),
                    },
                    {
                      key: 'close-left',
                      label: t('关闭左标签'),
                      disabled: !tabs
                        .slice(0, findTabIndex(item.key))
                        .some((tab) => tab.closable),
                    },
                    {
                      key: 'close-right',
                      label: t('关闭右标签'),
                      disabled: !tabs
                        .slice(findTabIndex(item.key) + 1)
                        .some((tab) => tab.closable),
                    },
                    {
                      key: 'close-other',
                      label: t('关闭其他标签'),
                      disabled: !tabs.some(
                        (tab) => tab.key !== item.key && tab.closable,
                      ),
                    },
                  ],
                  onClick: ({ key }) => {
                    if (key === 'refresh') {
                      void refreshTab(item.key);
                    }

                    if (key === 'close-left') {
                      void closeTabsByDirection(item.key, 'left');
                    }

                    if (key === 'close-right') {
                      void closeTabsByDirection(item.key, 'right');
                    }

                    if (key === 'close-other') {
                      void closeOtherTabs(item.key);
                    }
                  },
                }}
              >
                <span>{item.title}</span>
              </Dropdown>
            ),
            closable: item.closable,
            children: null,
          }))}
          onChange={(key) => {
            const targetTab = tabs.find((item) => item.key === key);
            if (!targetTab) {
              return;
            }

            setActiveKey(targetTab.key);
            navigate(targetTab.path);
          }}
          onEdit={(targetKey, action) => {
            if (action === 'remove' && typeof targetKey === 'string') {
              void closeTab(targetKey);
            }
          }}
          tabBarExtraContent={{
            right: (
              <Dropdown
                trigger={['click']}
                menu={{
                  items: [
                    {
                      key: 'refresh',
                      label: t('刷新'),
                    },
                    {
                      key: 'close-current',
                      label: t('关闭当前标签'),
                      disabled: !currentTab?.closable,
                    },
                    {
                      key: 'close-other',
                      label: t('关闭其他标签'),
                      disabled: tabs.length <= 1,
                    },
                    {
                      key: 'close-left',
                      label: t('关闭左标签'),
                      disabled: !tabs
                        .slice(0, findTabIndex(currentTab?.key ?? ''))
                        .some((tab) => tab.closable),
                    },
                    {
                      key: 'close-right',
                      label: t('关闭右标签'),
                      disabled: !tabs
                        .slice(findTabIndex(currentTab?.key ?? '') + 1)
                        .some((tab) => tab.closable),
                    },
                  ],
                  onClick: ({ key }) => {
                    if (key === 'refresh') {
                      void refreshTab(currentTab?.key);
                    }

                    if (key === 'close-current' && currentTab?.closable) {
                      void closeTab(currentTab.key);
                    }

                    if (key === 'close-other') {
                      void closeOtherTabs(currentTab?.key);
                    }

                    if (key === 'close-left' && currentTab) {
                      void closeTabsByDirection(currentTab.key, 'left');
                    }

                    if (key === 'close-right' && currentTab) {
                      void closeTabsByDirection(currentTab.key, 'right');
                    }
                  },
                }}
              >
                <Button type="text" aria-label={t('标签操作')}>
                  <MoreOutlined />
                </Button>
              </Dropdown>
            ),
          }}
        />
      ) : null}

      <div className={isManagedTabPage ? styles.content : undefined}>
        <div className={isManagedTabPage ? undefined : styles.hiddenKeepAlive}>
          <KeepAlive
            aliveRef={aliveRef}
            activeCacheKey={resolvedTab?.key ?? activeKey}
            max={Math.max(menuTabs.length + 20, 30)}
          >
            {isManagedTabPage ? children : null}
          </KeepAlive>
        </div>
        {!isManagedTabPage ? children : null}
      </div>
    </div>
  );
};
