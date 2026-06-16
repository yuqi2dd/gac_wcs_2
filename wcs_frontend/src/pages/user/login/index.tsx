import {
  LockOutlined,
  LoginOutlined,
  UserOutlined,
} from '@ant-design/icons';
import {
  LoginForm,
  ProFormCheckbox,
  ProFormText,
} from '@ant-design/pro-components';
import { Helmet, history, useModel } from '@umijs/max';
import { App, Alert, Typography } from 'antd';
import { createStyles } from 'antd-style';
import React, { startTransition, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Footer } from '@/components';
import { fetchCurrentUserContext, getAuthMode, login } from '@/services/auth';
import Settings from '../../../../config/defaultSettings';

const useStyles = createStyles(({ token }) => ({
  container: {
    display: 'flex',
    flexDirection: 'column',
    minHeight: '100vh',
    background:
      'linear-gradient(180deg, rgba(15,118,110,0.08) 0%, rgba(255,255,255,1) 44%)',
  },
  intro: {
    textAlign: 'center',
    marginBottom: 24,
  },
  helper: {
    color: token.colorTextSecondary,
  },
}));

type LoginFormValues = {
  username: string;
  password: string;
  rememberMe?: boolean;
};

const LoginPage: React.FC = () => {
  const { t } = useTranslation();
  const { styles } = useStyles();
  const { message } = App.useApp();
  const { setInitialState } = useModel('@@initialState');
  const [errorMessage, setErrorMessage] = useState<string>();
  const authMode = getAuthMode();

  const getRedirectUrl = () => {
    const urlParams = new URL(window.location.href).searchParams;
    const redirect = urlParams.get('redirect');
    return redirect?.startsWith('/') ? redirect : '/home/workbench';
  };

  const handleSubmit = async (values: LoginFormValues) => {
    try {
      await login(values);
      const context = await fetchCurrentUserContext();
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
      setErrorMessage(undefined);
      message.success(t('登录成功'));
      history.push(getRedirectUrl());
      return true;
    } catch (error) {
      const nextMessage =
        error instanceof Error ? error.message : t('登录失败，请稍后重试');
      setErrorMessage(nextMessage);
      message.error(nextMessage);
      return false;
    }
  };

  return (
    <div className={styles.container}>
      <Helmet>
        <title>{`${t('登录')} - ${Settings.title ?? 'WCS React'}`}</title>
      </Helmet>
      <div style={{ flex: 1, padding: '40px 16px' }}>
        <LoginForm<LoginFormValues>
          logo={<img alt="logo" src="/Worldline-Coconut-Horizontal.png" />}
          title="Workbench Collection System"
          subTitle="广汽汇理催收系统"
          onFinish={handleSubmit}
          initialValues={{
            username: authMode === 'mock' ? 'admin' : '',
            password: authMode === 'mock' ? 'admin123' : '',
            rememberMe: true,
          }}
        >
          {authMode === 'mock' && (
            <div className={styles.intro}>
              <Typography.Paragraph className={styles.helper}>
                {t('示例账号')}：admin / admin123
              </Typography.Paragraph>
              <Typography.Paragraph className={styles.helper}>
                {t('只读账号')}：collector / 123456
              </Typography.Paragraph>
            </div>
          )}

          {errorMessage && (
            <Alert
              type="error"
              showIcon
              style={{ marginBottom: 24 }}
              title={errorMessage}
            />
          )}

          <ProFormText
            name="username"
            fieldProps={{
              size: 'large',
              prefix: <UserOutlined />,
            }}
            placeholder={t('请输入用户名')}
            rules={[{ required: true, message: t('请输入用户名') }]}
          />

          <ProFormText.Password
            name="password"
            fieldProps={{
              size: 'large',
              prefix: <LockOutlined />,
            }}
            placeholder={t('请输入密码')}
            rules={[{ required: true, message: t('请输入密码') }]}
          />

          <div style={{ marginBottom: 24 }}>
            <ProFormCheckbox noStyle name="rememberMe">
              {t('记住我')}
            </ProFormCheckbox>
          </div>

          <button
            type="submit"
            style={{
              width: '100%',
              height: 44,
              border: 0,
              borderRadius: 8,
              background: '#0f766e',
              color: '#fff',
              cursor: 'pointer',
              fontSize: 16,
            }}
          >
            <LoginOutlined style={{ marginRight: 8 }} />
            {t('登录')}
          </button>
        </LoginForm>
      </div>
      <Footer />
    </div>
  );
};

export default LoginPage;
