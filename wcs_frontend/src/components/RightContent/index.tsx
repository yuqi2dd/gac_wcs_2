import { GlobalOutlined } from '@ant-design/icons';
import { useModel } from '@umijs/max';
import type { MenuProps } from 'antd';
import { Button } from 'antd';
import { createStyles } from 'antd-style';
import React from 'react';
import { useTranslation } from 'react-i18next';
import { setAppLanguage, supportedLanguages } from '@/locales';
import HeaderDropdown from '../HeaderDropdown';
import { HeaderStatus } from './HeaderStatus';

const useStyles = createStyles(({ token, css }) => ({
  action: css`
    display: inline-flex !important;
    align-items: center !important;
    gap: 8px;
    height: 36px !important;
    padding-inline: 0 !important;
    color: ${token.colorText} !important;
    border-radius: ${token.borderRadius}px !important;
  `,
  label: css`
    @media (max-width: 1200px) {
      display: none;
    }
  `,
}));

export const LangDropdown: React.FC = () => {
  const { t, i18n } = useTranslation();
  const { styles } = useStyles();
  const { setInitialState } = useModel('@@initialState');

  const items: MenuProps['items'] = supportedLanguages.map((item) => ({
    key: item.value,
    label: item.label,
  }));

  const onClick: MenuProps['onClick'] = ({ key }) => {
    const nextLanguage = String(key);
    void setAppLanguage(nextLanguage);
    setInitialState((state) => ({
      ...state,
      locale: nextLanguage,
    }));
  };

  const currentLanguageLabel =
    supportedLanguages.find(
      (item) => item.value === (i18n.resolvedLanguage ?? 'zh-CN'),
    )?.label ?? t('简体中文');

  return (
    <HeaderDropdown
      placement="bottomRight"
      arrow
      menu={{
        selectedKeys: [i18n.resolvedLanguage ?? 'zh-CN'],
        onClick,
        items,
        style: { minWidth: 140 },
      }}
    >
      <Button type="text" className={styles.action} aria-label={t('语言')}>
        <GlobalOutlined />
        <span className={styles.label}>{currentLanguageLabel}</span>
      </Button>
    </HeaderDropdown>
  );
};

export { HeaderStatus };
