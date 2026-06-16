import { IdcardOutlined } from '@ant-design/icons';
import { useModel } from '@umijs/max';
import type { MenuProps } from 'antd';
import { App, Button, Spin } from 'antd';
import { createStyles } from 'antd-style';
import React, { startTransition } from 'react';
import { useTranslation } from 'react-i18next';
import { switchPosition } from '@/services/auth';
import HeaderDropdown from '../HeaderDropdown';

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
    max-width: 160px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  `,
}));

export const PositionDropdown: React.FC = () => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const { message } = App.useApp();
  const { initialState, setInitialState } = useModel('@@initialState');

  if (!initialState?.currentUser) {
    return null;
  }

  if (!initialState.currentPosition) {
    return <Spin size="small" />;
  }

  const items: MenuProps['items'] = (initialState.positions ?? []).map((item) => ({
    key: item.positionId,
    label: item.positionName,
  }));

  const onClick: MenuProps['onClick'] = async ({ key }) => {
    const positionId = String(key);
    if (positionId === initialState.currentPosition?.positionId) {
      return;
    }

    const context = await switchPosition(positionId);
    startTransition(() => {
      setInitialState((state) => ({
        ...state,
        currentUser: context.currentUser,
        currentPosition: context.currentPosition,
        positions: context.positions,
        businessDate: context.businessDate,
        permissions: context.permissions,
      }));
    });
    message.success(t('切换岗位成功'));
  };

  return (
    <HeaderDropdown
      placement="bottomRight"
      arrow
      menu={{
        selectedKeys: [initialState.currentPosition.positionId],
        onClick,
        items,
      }}
    >
      <Button
        type="text"
        className={styles.trigger}
        disabled={(initialState.positions?.length ?? 0) <= 1}
      >
        <IdcardOutlined />
        <span className={styles.name}>
          {initialState.currentPosition.positionName ?? t('未选择岗位')}
        </span>
      </Button>
    </HeaderDropdown>
  );
};
