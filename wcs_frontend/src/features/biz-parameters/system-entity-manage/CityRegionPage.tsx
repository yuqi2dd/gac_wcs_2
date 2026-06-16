import { useAccess } from '@umijs/max';
import React from 'react';
import { EntityCrudPage } from './components/EntityCrudPage';
import { cityRegionConfig } from './entity-configs';

const CityRegionPage: React.FC = () => {
  const access = useAccess();

  return (
    <EntityCrudPage
      config={cityRegionConfig}
      canManage={access.canManageSystemEntityManage}
    />
  );
};

export default CityRegionPage;
