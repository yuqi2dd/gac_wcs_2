import { PageContainer } from '@ant-design/pro-components';
import { useAccess, useLocation, useNavigate, useOutlet } from '@umijs/max';
import { Spin } from 'antd';
import React, { useEffect } from 'react';
import { useTranslation } from 'react-i18next';

export const resolveTemplateManagementDefaultPath = (access: {
  canViewChannelTemplateAuth?: boolean;
  canViewSmsTemplates?: boolean;
  canViewScriptManagement?: boolean;
}) => {
  if (access.canViewChannelTemplateAuth) {
    return '/template-management/channel-template-auth';
  }

  if (access.canViewSmsTemplates) {
    return '/template-management/sms-template';
  }

  if (access.canViewScriptManagement) {
    return '/template-management/script-management';
  }

  return null;
};

const TemplateManagementPage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const location = useLocation();
  const navigate = useNavigate();
  const outlet = useOutlet();

  const normalizedPath = location.pathname.replace(/\/$/, '');
  const isRootPath =
    normalizedPath === '/template-management' ||
    normalizedPath === '/default/template-management';

  useEffect(() => {
    if (!isRootPath) {
      return;
    }

    const defaultPath = resolveTemplateManagementDefaultPath(access);
    if (defaultPath) {
      navigate(defaultPath, { replace: true });
    }
  }, [access, isRootPath, navigate]);

  if (isRootPath) {
    return (
      <PageContainer title={t('模板管理')}>
        <div style={{ padding: 48, textAlign: 'center' }}>
          <Spin />
        </div>
      </PageContainer>
    );
  }

  return outlet;
};

export default TemplateManagementPage;
