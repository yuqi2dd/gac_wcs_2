import {
  DeleteOutlined,
  EditOutlined,
  EyeOutlined,
  PlusOutlined,
  TeamOutlined,
} from '@ant-design/icons';
import {
  type ActionType,
  PageContainer,
  ProDescriptions,
  ProTable,
} from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Drawer, Popconfirm, Space, Table, Tag } from 'antd';
import React, { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createUser,
  deleteUser,
  getUserDetail,
  getUserPositions,
  getUserRoles,
  queryUsers,
  updateUser,
} from './api';
import { UserModal } from './components/UserModal';
import type {
  LegacyUser,
  UserCreatePayload,
  UserFilters,
  UserPositionDto,
  UserRoleDto,
  UserUpdatePayload,
} from './types';

type RelationView =
  | { type: 'positions'; title: string; rows: UserPositionDto[] }
  | { type: 'roles'; title: string; rows: UserRoleDto[] }
  | null;

const UserPage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<LegacyUser | undefined>();
  const [viewRecord, setViewRecord] = useState<LegacyUser | undefined>();
  const [viewOpen, setViewOpen] = useState(false);
  const [relationView, setRelationView] = useState<RelationView>(null);

  const columns: ProColumns<LegacyUser>[] = [
    { title: t('用户ID'), dataIndex: 'userId', width: 160 },
    { title: t('工号'), dataIndex: 'employeeNum', width: 140 },
    { title: t('中文名'), dataIndex: 'userNameCn', ellipsis: true },
    {
      title: t('英文名'),
      dataIndex: 'userNameEn',
      ellipsis: true,
      search: false,
    },
    { title: t('手机号'), dataIndex: 'phoneNum', width: 160 },
    {
      title: t('停用状态'),
      dataIndex: 'haltCode',
      width: 110,
      search: false,
      render: (_, record) => (
        <Tag color={record.haltCode === 'Y' ? 'error' : 'success'}>
          {record.haltCode === 'Y' ? t('停用') : t('启用')}
        </Tag>
      ),
    },
    {
      title: t('允许登录'),
      key: 'loginWindow',
      search: false,
      width: 140,
      render: (_, record) => `${record.loginS ?? '--'} ~ ${record.loginE ?? '--'}`,
    },
  ];

  const descriptionColumns = [
    { title: t('用户ID'), dataIndex: 'userId' },
    { title: t('工号'), dataIndex: 'employeeNum' },
    { title: t('证件号'), dataIndex: 'employeeIdNum' },
    { title: t('中文名'), dataIndex: 'userNameCn' },
    { title: t('英文名'), dataIndex: 'userNameEn' },
    { title: t('手机号'), dataIndex: 'phoneNum' },
    { title: t('分机号'), dataIndex: 'phoneExtNum' },
    { title: t('入职日期'), dataIndex: 'joinDate' },
    { title: t('离职日期'), dataIndex: 'dimissionDate' },
    {
      title: t('停用状态'),
      dataIndex: 'haltCode',
      renderText: (value: string) => (value === 'Y' ? t('停用') : t('启用')),
    },
    { title: t('停用原因'), dataIndex: 'haltReason' },
    { title: t('备注'), dataIndex: 'memo' },
  ];

  const reloadTable = () => actionRef.current?.reload();

  return (
    <PageContainer
      title={t('用户管理')}
      subTitle={t(
        '先迁移查询、查看、增删改和岗位角色关系查看，后续再叠加更深的人岗权联动。',
      )}
    >
      <ProTable<LegacyUser, UserFilters>
        rowKey="userId"
        actionRef={actionRef}
        columns={[
          ...columns,
          {
            title: t('操作'),
            valueType: 'option',
            width: 320,
            render: (_, record) => (
              <Space size={1}>
                <Button
                  type="link"
                  onClick={async () => {
                    setViewRecord(await getUserDetail(record.userId));
                    setViewOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {access.canManageUsers ? (
                  <Button
                    type="link"
                    onClick={async () => {
                      setCurrentRecord(await getUserDetail(record.userId));
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                ) : null}
                <Button
                  type="link"
                  onClick={async () => {
                    setRelationView({
                      type: 'positions',
                      title: `${record.userId} ${t('的岗位')}`,
                      rows: await getUserPositions(record.userId),
                    });
                  }}
                >
                  {t('岗位')}
                </Button>
                <Button
                  type="link"
                  onClick={async () => {
                    setRelationView({
                      type: 'roles',
                      title: `${record.userId} ${t('的角色')}`,
                      rows: await getUserRoles(record.userId),
                    });
                  }}
                >
                  {t('角色')}
                </Button>
                {access.canManageUsers ? (
                  <Popconfirm
                    title={`${t('确认删除用户')} ${record.userId}？`}
                    onConfirm={async () => {
                      await deleteUser(record.userId);
                      message.success(t('用户删除成功'));
                      reloadTable();
                    }}
                  >
                    <Button type="link" danger>
                      {t('删除')}
                    </Button>
                  </Popconfirm>
                ) : null}
              </Space>
            ),
          },
        ]}
        search={{ labelWidth: 110 }}
        toolBarRender={() =>
          access.canManageUsers
            ? [
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={() => {
                    setCurrentRecord(undefined);
                    setModalMode('create');
                    setModalOpen(true);
                  }}
                >
                  {t('新增用户')}
                </Button>,
              ]
            : []
        }
        request={async (params) => {
          const page = await queryUsers({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters: {
              userId: params.userId,
              employeeNum: params.employeeNum,
              userNameCn: params.userNameCn,
              phoneNum: params.phoneNum,
            },
          });

          return {
            data: page.list,
            success: true,
            total: page.total,
          };
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
      />

      <UserModal
        mode={modalMode}
        open={modalOpen}
        initialValues={currentRecord}
        onOpenChange={setModalOpen}
        onSubmit={async (values) => {
          if (modalMode === 'create') {
            await createUser(values as UserCreatePayload);
            message.success(t('用户创建成功'));
          } else if (currentRecord) {
            await updateUser(currentRecord.userId, values as UserUpdatePayload);
            message.success(t('用户更新成功'));
          }
          reloadTable();
        }}
      />

      <Drawer
        title={t('查看用户')}
        width={560}
        open={viewOpen}
        onClose={() => setViewOpen(false)}
        destroyOnHidden
      >
        {viewRecord ? (
          <ProDescriptions<LegacyUser>
            column={1}
            dataSource={viewRecord}
            columns={descriptionColumns}
          />
        ) : null}
      </Drawer>

      <Drawer
        title={relationView?.title}
        width={520}
        open={Boolean(relationView)}
        onClose={() => setRelationView(null)}
        destroyOnHidden
      >
        <Table
          rowKey={(record) =>
            relationView?.type === 'positions'
              ? (record as UserPositionDto).positionId
              : (record as unknown as UserRoleDto).roleId
          }
          pagination={false}
          dataSource={
            (relationView?.rows ?? []) as readonly Record<string, unknown>[]
          }
          columns={
            relationView?.type === 'positions'
              ? [
                  { title: t('岗位ID'), dataIndex: 'positionId' },
                  { title: t('岗位名称'), dataIndex: 'positionName' },
                  { title: t('岗位英文名'), dataIndex: 'positionNameEn' },
                ]
              : [
                  { title: t('角色ID'), dataIndex: 'roleId' },
                  { title: t('角色名称'), dataIndex: 'roleName' },
                  { title: t('角色英文名'), dataIndex: 'roleNameEn' },
                ]
          }
        />
      </Drawer>
    </PageContainer>
  );
};

export default UserPage;
