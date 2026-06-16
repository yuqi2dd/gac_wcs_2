import {
  BgColorsOutlined,
  LockOutlined,
  TranslationOutlined,
} from '@ant-design/icons';
import { PageContainer, ProCard } from '@ant-design/pro-components';
import { useModel } from '@umijs/max';
import { Button, Descriptions, Space, Tag, Typography } from 'antd';
import React, { startTransition, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { ChangePasswordModal } from '@/components/RightContent/ChangePasswordModal';
import { setAppLanguage, supportedLanguages } from '@/locales';

const ProfileSettingsPage: React.FC = () => {
  const { t } = useTranslation();
  const { initialState, setInitialState } = useModel('@@initialState');
  const [passwordModalOpen, setPasswordModalOpen] = useState(false);

  const currentUser = initialState?.currentUser;
  const currentPosition = initialState?.currentPosition;

  return (
    <PageContainer
      title={t('个人设置')}
      subTitle="先提供账号信息、岗位、语言与主题偏好的实用入口，后续再逐步接更完整的资料编辑。"
    >
      <Space direction="vertical" size={16} style={{ width: '100%' }}>
        <ProCard title={t('账号信息')}>
          <Descriptions column={{ xs: 1, md: 2 }}>
            <Descriptions.Item label="用户名">
              {currentUser?.username ?? '--'}
            </Descriptions.Item>
            <Descriptions.Item label="显示名称">
              {currentUser?.name ?? '--'}
            </Descriptions.Item>
            <Descriptions.Item label={t('当前岗位')}>
              {currentPosition?.positionName ?? '--'}
            </Descriptions.Item>
            <Descriptions.Item label={t('业务日期')}>
              {initialState?.businessDate ?? '--'}
            </Descriptions.Item>
          </Descriptions>
          <Space wrap style={{ marginTop: 16 }}>
            <Tag color="processing">真实会话入口</Tag>
            <Tag color="success">{t('修改密码成功，请重新登录')}</Tag>
          </Space>
        </ProCard>

        <ProCard title="偏好与安全">
          <Space direction="vertical" size={16} style={{ width: '100%' }}>
            <div>
              <Typography.Text strong>
                <TranslationOutlined style={{ marginRight: 8 }} />
                {t('语言偏好')}
              </Typography.Text>
              <div style={{ marginTop: 12 }}>
                <Space wrap>
                  {supportedLanguages.map((item) => (
                    <Button
                      key={item.value}
                      type={
                        initialState?.locale === item.value ? 'primary' : 'default'
                      }
                      onClick={async () => {
                        await setAppLanguage(item.value);
                        startTransition(() => {
                          setInitialState((state) => ({
                            ...state,
                            locale: item.value,
                          }));
                        });
                      }}
                    >
                      {item.label}
                    </Button>
                  ))}
                </Space>
              </div>
            </div>

            <div>
              <Typography.Text strong>
                <BgColorsOutlined style={{ marginRight: 8 }} />
                {t('主题偏好')}
              </Typography.Text>
              <Typography.Paragraph type="secondary" style={{ marginTop: 8 }}>
                主题和布局偏好由当前 React 项目独立持久化，不对齐旧 Angular 存储结构。
              </Typography.Paragraph>
              <Button
                type="default"
                onClick={() => {
                  startTransition(() => {
                    setInitialState((state) => ({
                      ...state,
                      settingDrawerOpen: true,
                    }));
                  });
                }}
              >
                {t('打开主题设置')}
              </Button>
            </div>

            <Space wrap>
              <Button
                type="primary"
                icon={<LockOutlined />}
                onClick={() => setPasswordModalOpen(true)}
              >
                {t('修改密码')}
              </Button>
            </Space>
          </Space>
        </ProCard>
      </Space>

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
          window.location.href = '/user/login';
        }}
      />
    </PageContainer>
  );
};

export default ProfileSettingsPage;
