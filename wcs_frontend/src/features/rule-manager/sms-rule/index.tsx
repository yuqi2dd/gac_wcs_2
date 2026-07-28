import React from 'react';
import DataSelectorConditionPage from '../data-selector/DataSelectorConditionPage';

/** 短信规则菜单页：TAB_001 / 短信模板结果。 */
const SmsRulePage: React.FC = () => (
  <DataSelectorConditionPage
    config={{
      title: '短信规则',
      apiPrefix: '/rule-manager/sms-rule',
    }}
  />
);

export default SmsRulePage;
