import { PageContainer } from '@ant-design/pro-components';
import { App, Button, Card, Flex, Form, Modal, Select, Space, Spin, Typography } from 'antd';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { getProcessDefinitions, updateNodePrivilege } from './api';
import type {
  ProcessDefinitionRecord,
  ProcessNodeRecord,
  UpdateNodePrivilegePayload,
} from './types';

const { Paragraph, Text, Title } = Typography;

const PRIVILEGE_OPTIONS = [
  { value: 'PEER', labelKey: '同级岗位审批' },
  { value: 'POSITION', labelKey: '指定岗位审批' },
  { value: 'USER', labelKey: '指定用户审批' },
  { value: 'HIGHER', labelKey: '上级岗位审批' },
] as const;

type EditingNode = {
  processName: string;
  node: ProcessNodeRecord;
};

const ProcessDefinitionPage: React.FC = () => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [form] = Form.useForm<UpdateNodePrivilegePayload>();
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [records, setRecords] = useState<ProcessDefinitionRecord[]>([]);
  const [editingNode, setEditingNode] = useState<EditingNode | undefined>();

  const privilegeOptions = useMemo(
    () =>
      PRIVILEGE_OPTIONS.map((item) => ({
        value: item.value,
        label: t(item.labelKey),
      })),
    [t],
  );

  const privilegeLabelMap = useMemo(
    () =>
      new Map(
        privilegeOptions.map((option) => [option.value, option.label] as const),
      ),
    [privilegeOptions],
  );

  const loadData = async () => {
    setLoading(true);
    try {
      const result = await getProcessDefinitions();
      setRecords(result);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadData();
  }, []);

  const openPrivilegeModal = (record: ProcessDefinitionRecord, node: ProcessNodeRecord) => {
    setEditingNode({
      processName: record.procDefNameCn || record.procDefNameEn || record.procDefKey,
      node,
    });
    form.setFieldsValue({
      nodePrivilege: node.nodePrivilege || undefined,
    });
  };

  const closePrivilegeModal = () => {
    setEditingNode(undefined);
    form.resetFields();
  };

  const submitPrivilege = async () => {
    if (!editingNode) {
      return;
    }
    const values = await form.validateFields();
    setSubmitting(true);
    try {
      await updateNodePrivilege(editingNode.node.nodeDefKey, values);
      message.success(t('节点审批权限更新成功'));
      closePrivilegeModal();
      await loadData();
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <PageContainer
      title={t('审批流程管理')}
      subTitle={t('查看全部审批流程及节点链路，并维护节点审批权限。')}
    >
      <Spin spinning={loading}>
        <Space direction="vertical" size={16} style={{ width: '100%' }}>
          {records.map((record) => (
            <Card
              key={record.procDefKey}
              title={
                <Space direction="vertical" size={0}>
                  <Title level={5} style={{ margin: 0 }}>
                    {record.procDefNameCn || record.procDefKey}
                  </Title>
                  <Text type="secondary">
                    {record.procDefNameEn || record.procDefKey}
                  </Text>
                </Space>
              }
            >
              {record.procDefDesc ? (
                <Paragraph type="secondary" style={{ marginBottom: 16 }}>
                  {record.procDefDesc}
                </Paragraph>
              ) : null}
              <Flex wrap gap={12} align="stretch">
                {record.nodes.map((node, index) => {
                  const isLast = index === record.nodes.length - 1;
                  return (
                    <React.Fragment key={node.nodeDefKey}>
                      <Card
                        size="small"
                        style={{ minWidth: 240, flex: '0 0 240px' }}
                        bodyStyle={{ display: 'flex', flexDirection: 'column', gap: 8 }}
                      >
                        <Text strong>{node.nodeDefNameCn || node.nodeDefKey}</Text>
                        <Text type="secondary">
                          {node.nodeDefNameEn || node.nodeDefKey}
                        </Text>
                        <Text>
                          {t('当前审批权限')}：
                          {privilegeLabelMap.get(node.nodePrivilege || '') ||
                            node.nodePrivilege ||
                            t('未设置')}
                        </Text>
                        <Button
                          type="link"
                          style={{ paddingInline: 0, alignSelf: 'flex-start' }}
                          onClick={() => openPrivilegeModal(record, node)}
                        >
                          {t('权限设置')}
                        </Button>
                      </Card>
                      {!isLast ? (
                        <Flex align="center" justify="center" style={{ minWidth: 32 }}>
                          <Text type="secondary">{'->'}</Text>
                        </Flex>
                      ) : null}
                    </React.Fragment>
                  );
                })}
              </Flex>
            </Card>
          ))}
          {!loading && records.length === 0 ? (
            <Card>
              <Text type="secondary">{t('暂无审批流程管理数据')}</Text>
            </Card>
          ) : null}
        </Space>
      </Spin>

      <Modal
        title={t('设置节点审批权限')}
        open={!!editingNode}
        onCancel={closePrivilegeModal}
        onOk={() => void submitPrivilege()}
        confirmLoading={submitting}
        destroyOnHidden
      >
        <Space direction="vertical" size={16} style={{ width: '100%' }}>
          <Text type="secondary">
            {editingNode
              ? `${editingNode.processName} / ${
                  editingNode.node.nodeDefNameCn ||
                  editingNode.node.nodeDefNameEn ||
                  editingNode.node.nodeDefKey
                }`
              : ''}
          </Text>
          <Form form={form} layout="vertical">
            <Form.Item
              label={t('审批权限')}
              name="nodePrivilege"
              rules={[{ required: true, message: t('请选择审批权限') }]}
            >
              <Select
                options={privilegeOptions}
                placeholder={t('请选择审批权限')}
              />
            </Form.Item>
          </Form>
        </Space>
      </Modal>
    </PageContainer>
  );
};

export default ProcessDefinitionPage;
