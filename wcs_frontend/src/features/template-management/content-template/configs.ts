import type { ManagedTemplateFeatureConfig } from './types';

export const smsTemplateFeatureConfig: ManagedTemplateFeatureConfig = {
  apiBasePath: '/template-management/sms-template',
  pageTitle: '短信模板',
  pageSubtitle: '维护短信模板内容、停用标识与短信属性占位符。',
  createTitle: '新增短信模板',
  editTitle: '编辑短信模板',
  detailTitle: '查看短信模板',
  deleteConfirmTitle: '确认删除短信模板 {{id}}？',
  showDisableFlag: true,
};

export const scriptManagementFeatureConfig: ManagedTemplateFeatureConfig = {
  apiBasePath: '/template-management/script-management',
  pageTitle: '话术管理',
  pageSubtitle: '维护话术模板内容与属性占位符。',
  createTitle: '新增话术模板',
  editTitle: '编辑话术模板',
  detailTitle: '查看话术模板',
  deleteConfirmTitle: '确认删除话术模板 {{id}}？',
  showDisableFlag: false,
};
