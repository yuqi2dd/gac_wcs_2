import { CalendarOutlined } from '@ant-design/icons';
import { useModel } from '@umijs/max';
import { Typography } from 'antd';
import { createStyles } from 'antd-style';
import React from 'react';
import { useTranslation } from 'react-i18next';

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
  `,
  text: css`
    color: ${token.colorText};
    margin-bottom: 0 !important;
  `,
}));

export const HeaderStatus: React.FC = () => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const { initialState } = useModel('@@initialState');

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
    </div>
  );
};
