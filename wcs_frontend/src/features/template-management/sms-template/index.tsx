import { useAccess } from '@umijs/max';
import React from 'react';
import { ManagedContentTemplatePage } from '../content-template/ManagedContentTemplatePage';
import { smsTemplateFeatureConfig } from '../content-template/configs';

const SmsTemplatePage: React.FC = () => {
  const access = useAccess();
  return (
    <ManagedContentTemplatePage
      config={smsTemplateFeatureConfig}
      canManage={access.canManageSmsTemplates}
    />
  );
};

export default SmsTemplatePage;
