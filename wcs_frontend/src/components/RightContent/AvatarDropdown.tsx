import {
  LockOutlined,
  LogoutOutlined,
  SettingOutlined,
  SkinOutlined,
  UserOutlined,
} from '@ant-design/icons';
import { history, useModel } from '@umijs/max';
import type { MenuProps } from 'antd';
import { Button, Spin } from 'antd';
import { createStyles } from 'antd-style';
import React, { startTransition, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { logout } from '@/services/auth';
import HeaderDropdown from '../HeaderDropdown';
import { ChangePasswordModal } from './ChangePasswordModal';

type GlobalHeaderRightProps = {
  children?: React.ReactNode;
};

const useStyles = createStyles(({ token, css }) => ({
  trigger: css`
    display: inline-flex !important;
    align-items: center !important;
    gap: 8px;
    height: 36px !important;
    padding-inline: 0 !important;
    color: ${token.colorText} !important;
  `,
  name: css`
    max-width: 120px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  `,
}));

const redirectToLogin = () => {
  const { pathname, search } = window.location;
  const params = new URLSearchParams({
    redirect: pathname + search,
  });
  history.replace({
    pathname: '/user/login',
    search: params.toString(),
  });
};

export const AvatarDropdown: React.FC<GlobalHeaderRightProps> = ({
  children,
}) => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const { initialState, setInitialState } = useModel('@@initialState');
  const [passwordModalOpen, setPasswordModalOpen] = useState(false);

  const handleLogout = async () => {
    await logout();
    startTransition(() => {
      setInitialState((state) => ({
        ...state,
        currentUser: undefined,
        currentPosition: undefined,
        positions: [],
        businessDate: undefined,
        permissions: [],
      }));
    });
    redirectToLogin();
  };

  const onMenuClick: MenuProps['onClick'] = ({ key }) => {
    if (key === 'settings') {
      history.push('/account/settings');
      return;
    }

    if (key === 'change-password') {
      setPasswordModalOpen(true);
      return;
    }

    if (key === 'theme') {
      startTransition(() => {
        setInitialState((state) => ({
          ...state,
          settingDrawerOpen: true,
        }));
      });
      return;
    }

    if (key === 'logout') {
      void handleLogout();
    }
  };

  if (!initialState?.currentUser) {
    return <Spin size="small" />;
  }

  const items: MenuProps['items'] = [
    {
      key: 'profile',
      icon: <UserOutlined />,
      label:
        initialState.currentUser.name ??
        initialState.currentUser.username ??
        t('当前用户'),
      disabled: true,
    },
    {
      key: 'settings',
      icon: <SettingOutlined />,
      label: t('个人设置'),
    },
    {
      key: 'change-password',
      icon: <LockOutlined />,
      label: t('修改密码'),
    },
    {
      key: 'theme',
      icon: <SkinOutlined />,
      label: t('主题设置'),
    },
    {
      type: 'divider',
    },
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: t('退出登录'),
    },
  ];

  return (
    <>
      <HeaderDropdown
        placement="bottomRight"
        menu={{
          selectedKeys: [],
          onClick: onMenuClick,
          items,
        }}
        arrow
      >
        {children ?? (
          <Button type="text" className={styles.trigger}>
            <UserOutlined />
            <span className={styles.name}>
              {initialState.currentUser.name ?? initialState.currentUser.username}
            </span>
          </Button>
        )}
      </HeaderDropdown>
      <ChangePasswordModal
        open={passwordModalOpen}
        onOpenChange={setPasswordModalOpen}
        onSuccess={async () => {
          startTransition(() => {
            setInitialState((state) => ({
              ...state,
              currentUser: undefined,
              currentPosition: undefined,
              positions: [],
              businessDate: undefined,
              permissions: [],
            }));
          });
          redirectToLogin();
        }}
      />
    </>
  );
};
