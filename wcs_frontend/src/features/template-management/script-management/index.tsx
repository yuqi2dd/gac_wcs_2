import { useAccess } from '@umijs/max';
import React from 'react';
import { ManagedContentTemplatePage } from '../content-template/ManagedContentTemplatePage';
import { scriptManagementFeatureConfig } from '../content-template/configs';

const ScriptManagementPage: React.FC = () => {
  const access = useAccess();

  return (
    <ManagedContentTemplatePage
      config={scriptManagementFeatureConfig}
      canManage={access.canManageScriptManagement}
    />
  );
};

export default ScriptManagementPage;
