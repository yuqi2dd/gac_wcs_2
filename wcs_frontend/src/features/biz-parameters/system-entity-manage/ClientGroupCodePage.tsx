import { useAccess } from '@umijs/max';
import React from 'react';
import { EntityCrudPage } from './components/EntityCrudPage';
import { clientGroupCodeConfig } from './entity-configs';

const ClientGroupCodePage: React.FC = () => {
  const access = useAccess();

  return (
    <EntityCrudPage
      config={clientGroupCodeConfig}
      canManage={access.canManageSystemEntityManage}
    />
  );
};

export default ClientGroupCodePage;
