import { PageContainer } from '@ant-design/pro-components';
import { useLocation, useNavigate, useOutlet } from '@umijs/max';
import { Card, Col, Menu, Row } from 'antd';
import React from 'react';
import { useTranslation } from 'react-i18next';

const menuItems = [
  {
    key: '/biz-parameters/system-entity-manage/attachment-type-list',
    label: '附件类型',
  },
  {
    key: '/biz-parameters/system-entity-manage/city-region',
    label: '区域',
  },
  {
    key: '/biz-parameters/system-entity-manage/fraud-flag',
    label: '欺诈标识',
  },
  {
    key: '/biz-parameters/system-entity-manage/client-group-code',
    label: '敏感客户群标识',
  },
];

const SystemEntityManagePage: React.FC = () => {
  const { t } = useTranslation();
  const location = useLocation();
  const navigate = useNavigate();
  const outlet = useOutlet();

  return (
    <PageContainer title={t('代码表管理')}>
      <Row gutter={16}>
        <Col xs={24} lg={7}>
          <Card title={t('代码表管理')}>
            <Menu
              mode="inline"
              selectedKeys={[location.pathname]}
              items={menuItems.map((item) => ({
                key: item.key,
                label: t(item.label),
              }))}
              onClick={({ key }) => navigate(key)}
            />
          </Card>
        </Col>
        <Col xs={24} lg={17}>
          <Card title={t('代码表管理')}>{outlet}</Card>
        </Col>
      </Row>
    </PageContainer>
  );
};

export default SystemEntityManagePage;
