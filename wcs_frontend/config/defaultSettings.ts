import type { ProLayoutProps } from '@ant-design/pro-components';

const Settings: ProLayoutProps & {
  logo?: string;
} = {
  navTheme: 'light',
  colorPrimary: '#0f766e',
  layout: 'mix',
  contentWidth: 'Fluid',
  fixedHeader: true,
  fixSiderbar: true,
  colorWeak: false,
  title: 'WCS React',
  logo: '/logo.svg',
  iconfontUrl: '',
  token: {
    pageContainer: {
      paddingBlockPageContainerContent: 10,
      paddingInlinePageContainerContent: 10,
    },
  },
};

export default Settings;
