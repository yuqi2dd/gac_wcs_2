import {
  CheckCircleOutlined,
  ClusterOutlined,
  DeploymentUnitOutlined,
  PartitionOutlined,
} from '@ant-design/icons';
import { PageContainer, ProCard } from '@ant-design/pro-components';
import { Col, Row, Space, Statistic, Tag, Typography } from 'antd';
import React from 'react';

/**
 * 工作台首页：展示迁移真实进度（与 docs/migration ledger 口径对齐，定期随脚本更新）。
 * 详细数据见 docs/migration/menu-progress-ledger.csv
 */
const summaryCards = [
  {
    title: '叶菜单进度',
    value: '68/169',
    icon: <CheckCircleOutlined />,
    extra: 'SM_MODEL_NEW 已登记约 40%；详见 docs/migration/README.md',
  },
  {
    title: '当前策略',
    value: '并行迁移',
    icon: <DeploymentUnitOutlined />,
    extra: '旧 JSP 只读参考，新 React + Spring Boot 独立演进',
  },
  {
    title: '任务页签',
    value: '15 / 22',
    icon: <PartitionOutlined />,
    extra: '未迁移页签在任务详情中显式占位提示',
  },
  {
    title: '操作按钮',
    value: '10 / 23',
    icon: <ClusterOutlined />,
    extra: '未迁移操作在抽屉中标记「暂未迁移」',
  },
];

const Home: React.FC = () => {
  return (
    <PageContainer
      title="催收工作台"
      subTitle="WCS React 前端已承接约 1/3 旧菜单；剩余按 L1–L4 分级与平台债优先推进。"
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
          <ProCard
            title="迁移焦点"
            extra={<Tag color="processing">进行中</Tag>}
          >
            <Space direction="vertical" size={12}>
              <Typography.Text>
                1. L1 CRUD 强制使用共享 CrudPage；L2 统一分页/下载适配
              </Typography.Text>
              <Typography.Text>
                2. 接线完整性：SQL / routes / access / menu-permission-map（CI 脚本校验）
              </Typography.Text>
              <Typography.Text>
                3. 平台债优先：规则引擎、分配决策器、审批待办、页签/按钮
              </Typography.Text>
              <Typography.Text>
                4. 剩余队列见 docs/migration/remaining-menu-queue.md
              </Typography.Text>
            </Space>
          </ProCard>
        </Col>
      </Row>
    </PageContainer>
  );
};

export default Home;
