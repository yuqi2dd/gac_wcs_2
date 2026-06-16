import { useAccess } from '@umijs/max';
import React from 'react';
import { EntityCrudPage } from './components/EntityCrudPage';
import { attachmentTypeConfig } from './entity-configs';

const AttachmentTypePage: React.FC = () => {
  const access = useAccess();

  return (
    <EntityCrudPage
      config={attachmentTypeConfig}
      canManage={access.canManageSystemEntityManage}
    />
  );
};

export default AttachmentTypePage;
