import { Button, Card, Result } from 'antd';
import React from 'react';

type ErrorBoundaryState = {
  hasError: boolean;
  error: Error | null;
};

export default class ErrorBoundary extends React.Component<
  { children: React.ReactNode },
  ErrorBoundaryState
> {
  state: ErrorBoundaryState = {
    hasError: false,
    error: null,
  };

  static getDerivedStateFromError(error: Error): Partial<ErrorBoundaryState> {
    return {
      hasError: true,
      error,
    };
  }

  componentDidCatch(error: Error, info: React.ErrorInfo) {
    console.error('[ErrorBoundary]', error, info.componentStack);
  }

  render() {
    if (!this.state.hasError || !this.state.error) {
      return this.props.children;
    }

    return (
      <Card variant="borderless" style={{ margin: 24 }}>
        <Result
          status="error"
          title="页面渲染失败"
          subTitle="请刷新页面后重试，如果问题持续出现，再继续排查对应模块。"
          extra={[
            <Button key="reload" type="primary" onClick={() => window.location.reload()}>
              刷新页面
            </Button>,
            <Button key="home" href="/home/workbench">
              返回首页
            </Button>,
          ]}
        />
      </Card>
    );
  }
}
