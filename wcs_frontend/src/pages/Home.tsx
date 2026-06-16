import {
  CheckCircleOutlined,
  DatabaseOutlined,
  DeploymentUnitOutlined,
  SearchOutlined,
} from '@ant-design/icons';
import { PageContainer, ProCard } from '@ant-design/pro-components';
import { Col, Row, Space, Statistic, Tag, Typography } from 'antd';
import React from 'react';

const summaryCards = [
  {
    title: '迁移进度',
    value: '骨架已就绪',
    icon: <CheckCircleOutlined />,
    extra: '登录、布局、国际化、查询页、抽屉流已落基线',
  },
  {
    title: '当前策略',
    value: '并行迁移',
    icon: <DeploymentUnitOutlined />,
    extra: '旧 Angular 持续提供业务参考，新 React 独立演进',
  },
  {
    title: '查询能力',
    value: '1 个示例页',
    icon: <SearchOutlined />,
    extra: '任务查询页已具备筛选、列表、详情抽屉',
  },
  {
    title: '动作流能力',
    value: '1 个示例流',
    icon: <DatabaseOutlined />,
    extra: '任务重分配已具备选择、打开抽屉、提交动作闭环',
  },
];

const Home: React.FC = () => {
  return (
    <PageContainer
      title="催收工作台"
      subTitle="WCS React 基座已经建立，可以在这里逐步承接旧 Angular 页面。"
    >
      <Row gutter={[16, 16]}>
        {summaryCards.map((item) => (
          <Col key={item.title} xs={24} sm={12} xl={6}>
            <ProCard>
              <Statistic title={item.title} value={item.value} prefix={item.icon} />
              <Typography.Paragraph
                type="secondary"
                style={{ marginTop: 12, marginBottom: 0 }}
              >
                {item.extra}
              </Typography.Paragraph>
            </ProCard>
          </Col>
        ))}
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: 8 }}>
        <Col span={24}>
          <ProCard title="首批迁移范围" extra={<Tag color="processing">Phase 1</Tag>}>
            <Space direction="vertical" size={12}>
              <Typography.Text>1. 登录与鉴权壳层</Typography.Text>
              <Typography.Text>2. 主布局、菜单、主题设置、个人设置</Typography.Text>
              <Typography.Text>3. 任务查询页</Typography.Text>
              <Typography.Text>4. 任务重分配抽屉流</Typography.Text>
            </Space>
          </ProCard>
        </Col>
      </Row>
    </PageContainer>
  );
};

export default Home;
