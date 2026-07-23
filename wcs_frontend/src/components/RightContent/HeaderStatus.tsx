import { CalendarOutlined, MailOutlined } from '@ant-design/icons';
import { history, useModel } from '@umijs/max';
import { Badge, Typography } from 'antd';
import { createStyles } from 'antd-style';
import React, { useCallback, useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  fetchUnreadCount,
  UNREAD_MESSAGE_REFRESH_EVENT,
} from '@/features/message-notice/message-manage/api';

const useStyles = createStyles(({ token, css }) => ({
  list: css`
    display: inline-flex;
    align-items: center;
    gap: 28px;
    color: ${token.colorText};

    @media (max-width: 1200px) {
      gap: 16px;
    }

    @media (max-width: 992px) {
      display: none;
    }
  `,
  item: css`
    display: inline-flex !important;
    align-items: center !important;
    justify-content: center !important;
    height: 36px !important;
    min-width: 36px;
    padding-inline: 8px !important;
    padding-block: 0 !important;
    border-radius: ${token.borderRadius}px !important;
    gap: 6px;
  `,
  message: css`
    cursor: pointer;
    user-select: none;
  `,
  text: css`
    color: ${token.colorText};
    margin-bottom: 0 !important;
  `,
  unread: css`
    font-weight: 700;
    color: ${token.colorError} !important;
  `,
}));

/**
 * 顶栏业务日期 + 未读消息数（对齐旧 home.jsp Message(N)）。
 */
export const HeaderStatus: React.FC = () => {
  const { t } = useTranslation();
  const { styles, cx } = useStyles();
  const { initialState } = useModel('@@initialState');
  const [unreadCount, setUnreadCount] = useState(0);

  const refreshUnread = useCallback(async () => {
    if (!initialState?.currentUser) {
      setUnreadCount(0);
      return;
    }
    try {
      const data = await fetchUnreadCount();
      setUnreadCount(data?.count ?? 0);
    } catch {
      // 轮询失败时保持上次数量，避免顶栏抖动
    }
  }, [initialState?.currentUser]);

  useEffect(() => {
    void refreshUnread();
    const timer = window.setInterval(() => {
      void refreshUnread();
    }, 60_000);
    const onRefresh = () => {
      void refreshUnread();
    };
    window.addEventListener(UNREAD_MESSAGE_REFRESH_EVENT, onRefresh);
    return () => {
      window.clearInterval(timer);
      window.removeEventListener(UNREAD_MESSAGE_REFRESH_EVENT, onRefresh);
    };
  }, [refreshUnread]);

  if (!initialState?.currentUser) {
    return null;
  }

  return (
    <div className={styles.list}>
      <span className={styles.item} title={t('业务日期')}>
        <CalendarOutlined />
        <Typography.Text className={styles.text}>
          {initialState.businessDate ?? '--'}
        </Typography.Text>
      </span>
      <span
        className={cx(styles.item, styles.message)}
        title={t('消息')}
        onClick={() => history.push('/message-notice/message-manage')}
      >
        <Badge count={unreadCount} size="small" overflowCount={99}>
          <MailOutlined />
        </Badge>
        <Typography.Text
          className={cx(styles.text, unreadCount > 0 ? styles.unread : undefined)}
        >
          {t('消息')}({unreadCount})
        </Typography.Text>
      </span>
    </div>
  );
};
