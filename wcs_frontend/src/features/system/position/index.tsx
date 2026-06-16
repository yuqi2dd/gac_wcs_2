import {
  DeleteOutlined,
  EditOutlined,
  PlusOutlined,
  SaveOutlined,
} from '@ant-design/icons';
import {
  PageContainer,
  ProDescriptions,
  ProForm,
  ProFormDigit,
  ProFormSelect,
} from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import {
  App,
  Button,
  Card,
  Col,
  Empty,
  Popconfirm,
  Row,
  Space,
  Table,
  Tabs,
  Tree,
} from 'antd';
import type { DataNode } from 'antd/es/tree';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  addPositionUsers,
  createPosition,
  deletePosition,
  deletePositionUser,
  getPositionDetail,
  getPositionRoles,
  getPositionTree,
  getPositionUsers,
  queryAssignableRoles,
  queryAssignableUsers,
  updatePosition,
  updatePositionRoles,
  updatePositionUserPower,
} from './api';
import { PositionModal } from './components/PositionModal';
import type {
  PositionAssignedRole,
  PositionAssignedUser,
  PositionCreatePayload,
  PositionDetail,
  PositionTreeNode,
  PositionUpdatePayload,
} from './types';

const buildTreeData = (nodes: PositionTreeNode[]): DataNode[] => {
  const nodeMap = new Map<string, DataNode>();

  nodes.forEach((item) => {
    nodeMap.set(item.id, {
      key: item.id,
      title: `${item.name}${item.nameEn ? ` (${item.nameEn})` : ''}`,
      children: [],
    });
  });

  const roots: DataNode[] = [];
  nodes.forEach((item) => {
    const currentNode = nodeMap.get(item.id);
    if (!currentNode) {
      return;
    }

    const parentId = item.parentId?.trim() || null;
    const parentNode =
      parentId && parentId !== item.id ? nodeMap.get(parentId) : undefined;

    if (!parentNode) {
      roots.push(currentNode);
      return;
    }

    const children = Array.isArray(parentNode.children)
      ? parentNode.children
      : [];
    parentNode.children = [...children, currentNode];
  });

  return roots;
};

const PositionPage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const { message } = App.useApp();
  const [treeNodes, setTreeNodes] = useState<PositionTreeNode[]>([]);
  const [expandedKeys, setExpandedKeys] = useState<React.Key[]>([]);
  const [selectedId, setSelectedId] = useState<string>();
  const [detail, setDetail] = useState<PositionDetail>();
  const [users, setUsers] = useState<PositionAssignedUser[]>([]);
  const [roles, setRoles] = useState<PositionAssignedRole[]>([]);
  const [userOptions, setUserOptions] = useState<
    { label: string; value: string }[]
  >([]);
  const [roleOptions, setRoleOptions] = useState<
    { label: string; value: string }[]
  >([]);
  const [userAssigning, setUserAssigning] = useState(false);
  const [roleAssigning, setRoleAssigning] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);

  const refreshTree = async (nextSelectedId?: string) => {
    const nodes = await getPositionTree();
    setTreeNodes(nodes);
    setExpandedKeys(nodes.map((item) => item.id));
    const preferredId = nextSelectedId ?? selectedId;
    const selected = nodes.some((item) => item.id === preferredId)
      ? preferredId
      : nodes[0]?.id;
    if (selected) {
      setSelectedId(selected);
    }
  };

  const refreshCurrent = async (positionId = selectedId) => {
    if (!positionId) {
      return;
    }

    const [nextDetail, nextUsers, nextRoles] = await Promise.all([
      getPositionDetail(positionId),
      getPositionUsers(positionId),
      getPositionRoles(positionId),
    ]);
    setDetail(nextDetail);
    setUsers(nextUsers);
    setRoles(nextRoles);
  };

  useEffect(() => {
    void refreshTree();
    void queryAssignableUsers().then((page) =>
      setUserOptions(
        page.list.map((item) => ({
          value: item.userId,
          label: `${item.userId}${item.userNameCn ? ` / ${item.userNameCn}` : ''}`,
        })),
      ),
    );
    void queryAssignableRoles().then((page) =>
      setRoleOptions(
        page.list.map((item) => ({
          value: item.roleId,
          label: `${item.roleId}${item.roleName ? ` / ${item.roleName}` : ''}`,
        })),
      ),
    );
  }, []);

  useEffect(() => {
    void refreshCurrent();
  }, [selectedId]);

  const treeData = useMemo(() => buildTreeData(treeNodes), [treeNodes]);

  return (
    <PageContainer
      title={t('岗位管理')}
      subTitle={t(
        '沿用旧系统的树形管理心智，但先把数据结构、详情区和人岗角色关系落到 React 体系里。',
      )}
    >
      <Row gutter={16} align="stretch">
        <Col xs={24} lg={8} xl={7}>
          <Card
            title={t('岗位树')}
            extra={
              access.canManagePositions ? (
                <Button
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={() => {
                    setModalMode('create');
                    setModalOpen(true);
                  }}
                >
                  {t('新增子岗位')}
                </Button>
              ) : null
            }
          >
            {treeData.length ? (
              <Tree
                expandedKeys={expandedKeys}
                selectedKeys={selectedId ? [selectedId] : []}
                treeData={treeData}
                onExpand={(keys) => setExpandedKeys(keys)}
                onSelect={(keys) => setSelectedId(keys[0] as string)}
              />
            ) : (
              <Empty description={t('暂无岗位数据')} />
            )}
          </Card>
        </Col>

        <Col xs={24} lg={16} xl={17}>
          <Space direction="vertical" size={16} style={{ display: 'flex' }}>
            <Card
              title={t('岗位详情')}
              extra={
                detail && access.canManagePositions ? (
                  <Space size={16}>
                    <Button
                      icon={<EditOutlined />}
                      onClick={() => {
                        setModalMode('edit');
                        setModalOpen(true);
                      }}
                    >
                      {t('编辑当前岗位')}
                    </Button>
                    <Popconfirm
                      title={`${t('确认删除岗位')} ${detail.positionId}？`}
                      onConfirm={async () => {
                        await deletePosition(detail.positionId);
                        message.success(t('岗位删除成功'));
                        setDetail(undefined);
                        setSelectedId(undefined);
                        await refreshTree();
                      }}
                    >
                      <Button danger icon={<DeleteOutlined />}>
                        {t('删除当前岗位')}
                      </Button>
                    </Popconfirm>
                  </Space>
                ) : null
              }
            >
              {detail ? (
                <ProDescriptions<PositionDetail>
                  column={2}
                  dataSource={detail}
                  columns={[
                    { title: t('岗位ID'), dataIndex: 'positionId' },
                    { title: t('上级岗位ID'), dataIndex: 'parentPositionId' },
                    { title: t('岗位名称'), dataIndex: 'positionName' },
                    { title: t('岗位英文名'), dataIndex: 'positionNameEn' },
                    { title: t('岗位描述'), dataIndex: 'positionDesc', span: 2 },
                    {
                      title: t('外包岗位'),
                      dataIndex: 'isOutsource',
                      renderText: (value: string) =>
                        value === 'Y' ? t('是') : t('否'),
                    },
                  ]}
                />
              ) : (
                <Empty description={t('请选择左侧岗位')} />
              )}
            </Card>

            <Card bodyStyle={{ paddingTop: 12 }}>
              <Tabs
                items={[
                  {
                    key: 'users',
                    label: t('岗位用户'),
                    children: detail ? (
                      <Space direction="vertical" size={16} style={{ display: 'flex' }}>
                        {access.canManagePositions ? (
                          <ProForm<{ userIds: string[] }>
                            submitter={{
                              searchConfig: { submitText: t('追加用户') },
                              submitButtonProps: {
                                loading: userAssigning,
                                icon: <SaveOutlined />,
                              },
                              resetButtonProps: false,
                            }}
                            onFinish={async (values) => {
                              setUserAssigning(true);
                              try {
                                await addPositionUsers(detail.positionId, values.userIds ?? []);
                                message.success(t('岗位用户更新成功'));
                                await refreshCurrent(detail.positionId);
                                return true;
                              } finally {
                                setUserAssigning(false);
                              }
                            }}
                          >
                            <ProFormSelect
                              name="userIds"
                              label={t('选择用户')}
                              mode="multiple"
                              options={userOptions}
                              rules={[{ required: true, message: t('请选择至少一个用户') }]}
                            />
                          </ProForm>
                        ) : null}

                        <Table
                          rowKey="userId"
                          pagination={false}
                          dataSource={users}
                          columns={[
                            { title: t('用户ID'), dataIndex: 'userId' },
                            { title: t('工号'), dataIndex: 'employeeNum' },
                            { title: t('中文名'), dataIndex: 'userNameCn' },
                            { title: t('手机号'), dataIndex: 'phoneNum' },
                            {
                              title: t('权重'),
                              dataIndex: 'power',
                              width: 180,
                              render: (value, record) =>
                                access.canManagePositions ? (
                                  <ProForm<{ power: number }>
                                    submitter={{
                                      searchConfig: { submitText: t('保存') },
                                      resetButtonProps: false,
                                      submitButtonProps: { size: 'small' },
                                    }}
                                    initialValues={{ power: value ?? 0 }}
                                    onFinish={async (values) => {
                                      await updatePositionUserPower(
                                        detail.positionId,
                                        record.userId,
                                        values.power,
                                      );
                                      message.success(t('用户权重已更新'));
                                      await refreshCurrent(detail.positionId);
                                      return true;
                                    }}
                                  >
                                    <ProFormDigit
                                      name="power"
                                      noStyle
                                      min={0}
                                      fieldProps={{ style: { width: 88 } }}
                                    />
                                  </ProForm>
                                ) : (
                                  value ?? '--'
                                ),
                            },
                            access.canManagePositions
                              ? {
                                  title: t('操作'),
                                  width: 120,
                                  render: (_: unknown, record: PositionAssignedUser) => (
                                    <Popconfirm
                                      title={`${t('确认移除用户')} ${record.userId}？`}
                                      onConfirm={async () => {
                                        await deletePositionUser(
                                          detail.positionId,
                                          record.userId,
                                        );
                                        message.success(t('岗位用户移除成功'));
                                        await refreshCurrent(detail.positionId);
                                      }}
                                    >
                                      <Button type="link" danger>
                                        {t('移除')}
                                      </Button>
                                    </Popconfirm>
                                  ),
                                }
                              : {},
                          ]}
                        />
                      </Space>
                    ) : (
                      <Empty description={t('请选择岗位后查看用户')} />
                    ),
                  },
                  {
                    key: 'roles',
                    label: t('岗位角色'),
                    children: detail ? (
                      <ProForm<{ roleIds: string[] }>
                        submitter={{
                          searchConfig: { submitText: t('保存岗位角色') },
                          submitButtonProps: {
                            loading: roleAssigning,
                            icon: <SaveOutlined />,
                          },
                          resetButtonProps: false,
                        }}
                        initialValues={{ roleIds: roles.map((item) => item.roleId) }}
                        onFinish={async (values) => {
                          setRoleAssigning(true);
                          try {
                            await updatePositionRoles(
                              detail.positionId,
                              values.roleIds ?? [],
                            );
                            message.success(t('岗位角色更新成功'));
                            await refreshCurrent(detail.positionId);
                            return true;
                          } finally {
                            setRoleAssigning(false);
                          }
                        }}
                      >
                        <ProFormSelect
                          name="roleIds"
                          label={t('角色列表')}
                          mode="multiple"
                          options={roleOptions}
                          disabled={!access.canManagePositions}
                        />
                        <Table
                          rowKey="roleId"
                          pagination={false}
                          dataSource={roles}
                          columns={[
                            { title: t('角色ID'), dataIndex: 'roleId' },
                            { title: t('角色名称'), dataIndex: 'roleName' },
                            { title: t('角色英文名'), dataIndex: 'roleNameEn' },
                          ]}
                        />
                      </ProForm>
                    ) : (
                      <Empty description={t('请选择岗位后查看角色')} />
                    ),
                  },
                ]}
              />
            </Card>
          </Space>
        </Col>
      </Row>

      <PositionModal
        mode={modalMode}
        open={modalOpen}
        initialValues={
          modalMode === 'create'
            ? {
                parentPositionId: selectedId ?? '',
              }
            : detail
        }
        onOpenChange={setModalOpen}
        onSubmit={async (values) => {
          if (modalMode === 'create') {
            await createPosition(values as PositionCreatePayload);
            message.success(t('岗位创建成功'));
            await refreshTree(values.positionId);
          } else if (detail) {
            await updatePosition(
              detail.positionId,
              values as PositionUpdatePayload,
            );
            message.success(t('岗位更新成功'));
            await refreshCurrent(detail.positionId);
            await refreshTree(detail.positionId);
          }
        }}
      />
    </PageContainer>
  );
};

export default PositionPage;
