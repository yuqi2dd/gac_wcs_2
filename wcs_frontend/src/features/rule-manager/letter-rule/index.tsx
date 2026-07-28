import React from 'react';
import DataSelectorConditionPage from '../data-selector/DataSelectorConditionPage';

/** 信函规则菜单页：TAB_002 / 信函 FormatTemplate 结果。 */
const LetterRulePage: React.FC = () => (
  <DataSelectorConditionPage
    config={{
      title: '信函规则',
      apiPrefix: '/rule-manager/letter-rule',
    }}
  />
);

export default LetterRulePage;
