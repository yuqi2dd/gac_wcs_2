import { SearchOutlined } from '@ant-design/icons';
import { PageContainer, ProCard } from '@ant-design/pro-components';
import {
  Button,
  Col,
  Descriptions,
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

type TaskStatus = '待处理' | '处理中' | '已承诺还款';

type TaskRecord = {
  id: string;
  caseNo: string;
  customerName: string;
  stage: string;
  assignee: string;
  amount: number;
  status: TaskStatus;
  updatedAt: string;
};

const mockTasks: TaskRecord[] = [
  {
    id: '1',
    caseNo: 'CASE-202606-001',
    customerName: '张三',
    stage: 'M1',
    assignee: '王敏',
    amount: 21800,
    status: '待处理',
    updatedAt: '2026-06-16 09:20',
  },
  {
    id: '2',
    caseNo: 'CASE-202606-002',
    customerName: '李四',
    stage: 'M2',
    assignee: '陈晨',
    amount: 46200,
    status: '处理中',
    updatedAt: '2026-06-16 10:05',
  },
  {
    id: '3',
    caseNo: 'CASE-202606-003',
    customerName: '王五',
    stage: 'M3',
    assignee: '赵磊',
    amount: 12990,
    status: '已承诺还款',
    updatedAt: '2026-06-15 18:36',
  },
];

const statusColors: Record<TaskStatus, string> = {
  待处理: 'default',
  处理中: 'processing',
  已承诺还款: 'success',
};

const TaskQueryPage: React.FC = () => {
  const { t } = useTranslation();
  const [form] = Form.useForm();
  const [selected, setSelected] = useState<TaskRecord | undefined>();
  const [, forceUpdate] = useState({});

  const dataSource = useMemo(() => {
    const values = form.getFieldsValue();
    return mockTasks.filter((item) => {
      const matchCaseNo = !values.caseNo || item.caseNo.includes(values.caseNo);
      const matchCustomer =
        !values.customerName || item.customerName.includes(values.customerName);
      const matchStatus = !values.status || item.status === values.status;
      return matchCaseNo && matchCustomer && matchStatus;
    });
  }, [form]);

  const columns: ColumnsType<TaskRecord> = [
    { title: t('案件号'), dataIndex: 'caseNo', width: 180 },
    { title: t('客户名称'), dataIndex: 'customerName', width: 120 },
    { title: t('案件阶段'), dataIndex: 'stage', width: 100 },
    { title: t('当前坐席'), dataIndex: 'assignee', width: 120 },
    {
      title: t('逾期金额'),
      dataIndex: 'amount',
      width: 140,
      render: (value: number) => value.toLocaleString('zh-CN'),
    },
    {
      title: t('状态'),
      dataIndex: 'status',
      width: 140,
      render: (value: TaskStatus) => <Tag color={statusColors[value]}>{t(value)}</Tag>,
    },
    { title: t('最后更新时间'), dataIndex: 'updatedAt', width: 180 },
    {
      title: t('操作'),
      key: 'action',
      width: 120,
      render: (_, record) => (
        <Button type="link" onClick={() => setSelected(record)}>
          {t('查看详情')}
        </Button>
      ),
    },
  ];

  return (
    <PageContainer
      title={t('任务查询')}
      subTitle="首批迁移示例：保留后台查询页的核心形态。"
    >
      <ProCard title={t('查询')}>
        <Form layout="vertical" form={form} onValuesChange={() => forceUpdate({})}>
          <Row gutter={16}>
            <Col xs={24} md={8}>
              <Form.Item name="caseNo" label={t('案件号')}>
                <Input placeholder={`${t('请输入')}${t('案件号')}`} />
              </Form.Item>
            </Col>
            <Col xs={24} md={8}>
              <Form.Item name="customerName" label={t('客户名称')}>
                <Input placeholder={`${t('请输入')}${t('客户名称')}`} />
              </Form.Item>
            </Col>
            <Col xs={24} md={8}>
              <Form.Item name="status" label={t('状态')}>
                <Select
                  allowClear
                  placeholder={`${t('请选择')}${t('状态')}`}
                  options={[
                    { label: t('待处理'), value: '待处理' },
                    { label: t('处理中'), value: '处理中' },
                    { label: t('已承诺还款'), value: '已承诺还款' },
                  ]}
                />
              </Form.Item>
            </Col>
          </Row>
          <Space>
            <Button type="primary" icon={<SearchOutlined />}>
              {t('查询')}
            </Button>
            <Button
              onClick={() => {
                form.resetFields();
                forceUpdate({});
              }}
            >
              {t('重置')}
            </Button>
          </Space>
        </Form>
      </ProCard>

      <ProCard title={t('任务查询')} style={{ marginTop: 16 }}>
        <Table
          rowKey="id"
          columns={columns}
          dataSource={dataSource}
          pagination={{ pageSize: 5 }}
          scroll={{ x: 1100 }}
        />
      </ProCard>

      <Drawer
        title={t('任务详情')}
        width={520}
        open={!!selected}
        onClose={() => setSelected(undefined)}
      >
        {selected && (
          <Descriptions column={1} bordered size="small">
            <Descriptions.Item label={t('案件号')}>{selected.caseNo}</Descriptions.Item>
            <Descriptions.Item label={t('客户名称')}>
              {selected.customerName}
            </Descriptions.Item>
            <Descriptions.Item label={t('案件阶段')}>{selected.stage}</Descriptions.Item>
            <Descriptions.Item label={t('当前坐席')}>{selected.assignee}</Descriptions.Item>
            <Descriptions.Item label={t('逾期金额')}>
              {selected.amount.toLocaleString('zh-CN')}
            </Descriptions.Item>
            <Descriptions.Item label={t('状态')}>
              {t(selected.status)}
            </Descriptions.Item>
            <Descriptions.Item label={t('最后更新时间')}>
              {selected.updatedAt}
            </Descriptions.Item>
          </Descriptions>
        )}
      </Drawer>
    </PageContainer>
  );
};

export default TaskQueryPage;
