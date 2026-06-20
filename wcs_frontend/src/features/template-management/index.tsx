import { PageContainer } from '@ant-design/pro-components';
import { useAccess, useLocation, useNavigate, useOutlet } from '@umijs/max';
import { Spin } from 'antd';
import React, { useEffect } from 'react';
import { useTranslation } from 'react-i18next';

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

    if (access.canViewChannelTemplateAuth) {
      navigate('/template-management/channel-template-auth', { replace: true });
      return;
    }

    if (access.canViewSmsTemplates) {
      navigate('/template-management/sms-template', { replace: true });
    }
  }, [
    access.canViewChannelTemplateAuth,
    access.canViewSmsTemplates,
    isRootPath,
    navigate,
  ]);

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
