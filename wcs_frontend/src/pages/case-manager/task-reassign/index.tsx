import { SendOutlined } from '@ant-design/icons';
import { PageContainer, ProCard } from '@ant-design/pro-components';
import {
  App,
  Button,
  Col,
  Drawer,
  Form,
  Input,
  Row,
  Select,
  Space,
  Table,
  Tag,
} from 'antd';
import type { ColumnsType } from 'antd/es/table';
import React, { useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

type Priority = '高' | '中' | '低';

type QueueRecord = {
  id: string;
  queueName: string;
  taskNo: string;
  customerName: string;
  currentPosition: string;
  currentUser: string;
  priority: Priority;
};

const mockRows: QueueRecord[] = [
  {
    id: '1',
    queueName: 'M1 常规队列',
    taskNo: 'TASK-1001',
    customerName: '张三',
    currentPosition: '电话催收一组',
    currentUser: '王敏',
    priority: '高',
  },
  {
    id: '2',
    queueName: 'M2 外访队列',
    taskNo: 'TASK-1002',
    customerName: '李四',
    currentPosition: '电话催收二组',
    currentUser: '陈晨',
    priority: '中',
  },
  {
    id: '3',
    queueName: 'M3 升级队列',
    taskNo: 'TASK-1003',
    customerName: '王五',
    currentPosition: '升级处理组',
    currentUser: '赵磊',
    priority: '低',
  },
];

const TaskReassignPage: React.FC = () => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [filters, setFilters] = useState<{
    queueName?: string;
    currentPosition?: string;
    priority?: Priority;
  }>({});
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [form] = Form.useForm();

  const dataSource = useMemo(
    () =>
      mockRows.filter((item) => {
        const matchQueue =
          !filters.queueName || item.queueName.includes(filters.queueName);
        const matchPosition =
          !filters.currentPosition ||
          item.currentPosition.includes(filters.currentPosition);
        const matchPriority =
          !filters.priority || item.priority === filters.priority;
        return matchQueue && matchPosition && matchPriority;
      }),
    [filters],
  );

  const columns: ColumnsType<QueueRecord> = [
    { title: t('任务队列'), dataIndex: 'queueName', width: 180 },
    { title: t('任务编号'), dataIndex: 'taskNo', width: 150 },
    { title: t('客户名称'), dataIndex: 'customerName', width: 120 },
    { title: t('当前岗位'), dataIndex: 'currentPosition', width: 180 },
    { title: t('当前用户'), dataIndex: 'currentUser', width: 120 },
    {
      title: t('优先级'),
      dataIndex: 'priority',
      width: 100,
      render: (value: Priority) => (
        <Tag color={value === '高' ? 'error' : value === '中' ? 'processing' : 'default'}>
          {t(value)}
        </Tag>
      ),
    },
  ];

  return (
    <PageContainer
      title={t('任务重分配')}
      subTitle="首批迁移示例：保留多选列表与动作抽屉这一类后台高频操作流。"
    >
      <ProCard title={t('查询')}>
        <Row gutter={16}>
          <Col xs={24} md={8}>
            <Form layout="vertical">
              <Form.Item label={t('任务队列')}>
                <Input
                  placeholder={`${t('请输入')}${t('任务队列')}`}
                  value={filters.queueName}
                  onChange={(event) =>
                    setFilters((state) => ({
                      ...state,
                      queueName: event.target.value,
                    }))
                  }
                />
              </Form.Item>
            </Form>
          </Col>
          <Col xs={24} md={8}>
            <Form layout="vertical">
              <Form.Item label={t('当前岗位')}>
                <Input
                  placeholder={`${t('请输入')}${t('当前岗位')}`}
                  value={filters.currentPosition}
                  onChange={(event) =>
                    setFilters((state) => ({
                      ...state,
                      currentPosition: event.target.value,
                    }))
                  }
                />
              </Form.Item>
            </Form>
          </Col>
          <Col xs={24} md={8}>
            <Form layout="vertical">
              <Form.Item label={t('优先级')}>
                <Select
                  allowClear
                  placeholder={`${t('请选择')}${t('优先级')}`}
                  value={filters.priority}
                  onChange={(value) =>
                    setFilters((state) => ({
                      ...state,
                      priority: value,
                    }))
                  }
                  options={[
                    { label: t('高'), value: '高' },
                    { label: t('中'), value: '中' },
                    { label: t('低'), value: '低' },
                  ]}
                />
              </Form.Item>
            </Form>
          </Col>
        </Row>
        <Space>
          <Button
            type="primary"
            onClick={() => {
              setFilters((state) => ({ ...state }));
            }}
          >
            {t('查询')}
          </Button>
          <Button
            onClick={() => {
              setFilters({});
            }}
          >
            {t('重置')}
          </Button>
        </Space>
      </ProCard>

      <ProCard
        title={t('待重分配任务')}
        style={{ marginTop: 16 }}
        extra={
          <Button
            type="primary"
            icon={<SendOutlined />}
            disabled={selectedRowKeys.length === 0}
            onClick={() => setDrawerOpen(true)}
          >
            {t('重分配')}
          </Button>
        }
      >
        <Table
          rowKey="id"
          columns={columns}
          dataSource={dataSource}
          rowSelection={{
            selectedRowKeys,
            onChange: setSelectedRowKeys,
          }}
          pagination={false}
          scroll={{ x: 980 }}
        />
      </ProCard>

      <Drawer
        title={t('任务重分配')}
        width={480}
        open={drawerOpen}
        onClose={() => setDrawerOpen(false)}
        destroyOnClose
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={(values) => {
            message.success(
              `${t('任务重分配成功')}：${selectedRowKeys.length} -> ${values.targetPosition} / ${values.targetUser}`,
            );
            setDrawerOpen(false);
            setSelectedRowKeys([]);
            form.resetFields();
          }}
        >
          <Form.Item
            name="targetPosition"
            label={t('目标岗位')}
            rules={[{ required: true, message: t('请选择目标岗位') }]}
          >
            <Select
              placeholder={t('请选择目标岗位')}
              options={[
                { label: '电话催收一组', value: '电话催收一组' },
                { label: '电话催收二组', value: '电话催收二组' },
                { label: '升级处理组', value: '升级处理组' },
              ]}
            />
          </Form.Item>

          <Form.Item
            name="targetUser"
            label={t('目标用户')}
            rules={[{ required: true, message: t('请选择目标用户') }]}
          >
            <Select
              placeholder={t('请选择目标用户')}
              options={[
                { label: '王敏', value: '王敏' },
                { label: '陈晨', value: '陈晨' },
                { label: '赵磊', value: '赵磊' },
              ]}
            />
          </Form.Item>

          <Form.Item name="remark" label={t('重分配备注')}>
            <Input.TextArea rows={4} placeholder={t('请输入重分配备注')} />
          </Form.Item>

          <Space>
            <Button onClick={() => setDrawerOpen(false)}>{t('取消')}</Button>
            <Button type="primary" htmlType="submit">
              {t('确认分配')}
            </Button>
          </Space>
        </Form>
      </Drawer>
    </PageContainer>
  );
};

export default TaskReassignPage;
