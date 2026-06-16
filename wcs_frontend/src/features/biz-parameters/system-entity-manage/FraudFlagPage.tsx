import { useAccess } from '@umijs/max';
import React from 'react';
import { EntityCrudPage } from './components/EntityCrudPage';
import { fraudFlagConfig } from './entity-configs';

const FraudFlagPage: React.FC = () => {
  const access = useAccess();

  return (
    <EntityCrudPage
      config={fraudFlagConfig}
      canManage={access.canManageSystemEntityManage}
    />
  );
};

export default FraudFlagPage;
