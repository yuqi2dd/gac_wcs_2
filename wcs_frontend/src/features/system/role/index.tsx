import {
  DeleteOutlined,
  EditOutlined,
  EyeOutlined,
  PlusOutlined,
  SafetyCertificateOutlined,
} from '@ant-design/icons';
import {
  type ActionType,
  ModalForm,
  PageContainer,
  ProDescriptions,
  ProFormSelect,
  ProTable,
} from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Drawer, Popconfirm, Space, Table } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createRole,
  deleteRole,
  getRoleDetail,
  getRoleModels,
  queryAssignableModels,
  queryRoles,
  updateRole,
  updateRoleModels,
} from './api';
import { RoleModal } from './components/RoleModal';
import type {
  RoleAssignedModel,
  RoleCreatePayload,
  RoleFilters,
  RoleRecord,
  RoleUpdatePayload,
} from './types';

const RolePage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<RoleRecord | undefined>();
  const [viewRecord, setViewRecord] = useState<RoleRecord | undefined>();
  const [viewOpen, setViewOpen] = useState(false);
  const [modelsOpen, setModelsOpen] = useState(false);
  const [modelOptions, setModelOptions] = useState<
    { label: string; value: string }[]
  >([]);
  const [currentRoleModels, setCurrentRoleModels] = useState<RoleAssignedModel[]>(
    [],
  );

  useEffect(() => {
    void queryAssignableModels().then((page) =>
      setModelOptions(
        page.list.map((item) => ({
          value: item.modelId,
          label: `${item.modelId}${item.modelName ? ` / ${item.modelName}` : ''}`,
        })),
      ),
    );
  }, []);

  const columns: ProColumns<RoleRecord>[] = [
    { title: t('角色ID'), dataIndex: 'roleId', width: 160 },
    { title: t('角色名称'), dataIndex: 'roleName', ellipsis: true },
    {
      title: t('角色英文名'),
      dataIndex: 'roleNameEn',
      ellipsis: true,
      search: false,
    },
    {
      title: t('角色描述'),
      dataIndex: 'roleDesc',
      ellipsis: true,
      search: false,
    },
  ];

  const reloadTable = () => actionRef.current?.reload();

  return (
    <PageContainer
      title={t('角色管理')}
      subTitle={t('先把角色 CRUD 和模块授权迁到 React，保留旧后台的角色模块授权边界。')}
    >
      <ProTable<RoleRecord, RoleFilters>
        rowKey="roleId"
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
                    setViewRecord(await getRoleDetail(record.roleId));
                    setViewOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {access.canManageRoles ? (
                  <Button
                    type="link"
                    onClick={async () => {
                      setCurrentRecord(await getRoleDetail(record.roleId));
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
                    setCurrentRecord(record);
                    setCurrentRoleModels(await getRoleModels(record.roleId));
                    setModelsOpen(true);
                  }}
                >
                  {t('模块授权')}
                </Button>
                {access.canManageRoles ? (
                  <Popconfirm
                    title={`${t('确认删除角色')} ${record.roleId}？`}
                    onConfirm={async () => {
                      await deleteRole(record.roleId);
                      message.success(t('角色删除成功'));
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
        search={{ labelWidth: 100 }}
        toolBarRender={() =>
          access.canManageRoles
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
                  {t('新增角色')}
                </Button>,
              ]
            : []
        }
        request={async (params) => {
          const page = await queryRoles({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters: {
              roleId: params.roleId,
              roleName: params.roleName,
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

      <RoleModal
        mode={modalMode}
        open={modalOpen}
        initialValues={currentRecord}
        onOpenChange={setModalOpen}
        onSubmit={async (values) => {
          if (modalMode === 'create') {
            await createRole(values as RoleCreatePayload);
            message.success(t('角色创建成功'));
          } else if (currentRecord) {
            await updateRole(currentRecord.roleId, values as RoleUpdatePayload);
            message.success(t('角色更新成功'));
          }
          reloadTable();
        }}
      />

      <Drawer
        title={t('查看角色')}
        width={560}
        open={viewOpen}
        onClose={() => setViewOpen(false)}
        destroyOnHidden
      >
        {viewRecord ? (
          <ProDescriptions<RoleRecord>
            column={1}
            dataSource={viewRecord}
            columns={[
              { title: t('角色ID'), dataIndex: 'roleId' },
              { title: t('角色名称'), dataIndex: 'roleName' },
              { title: t('角色英文名'), dataIndex: 'roleNameEn' },
              { title: t('角色描述'), dataIndex: 'roleDesc' },
              { title: t('角色英文描述'), dataIndex: 'roleDescEn' },
            ]}
          />
        ) : null}
      </Drawer>

      <ModalForm<{ modelIds: string[] }>
        title={`${t('模块授权')}${currentRecord ? ` - ${currentRecord.roleId}` : ''}`}
        open={modelsOpen}
        initialValues={{ modelIds: currentRoleModels.map((item) => item.modelId) }}
        modalProps={{ destroyOnHidden: true, maskClosable: false, width: 760 }}
        onOpenChange={setModelsOpen}
        onFinish={async (values) => {
          if (!currentRecord) {
            return false;
          }
          await updateRoleModels(currentRecord.roleId, values.modelIds ?? []);
          message.success(t('角色模块授权更新成功'));
          setCurrentRoleModels(await getRoleModels(currentRecord.roleId));
          return true;
        }}
      >
        <ProFormSelect
          name="modelIds"
          label={t('授权模块')}
          mode="multiple"
          options={modelOptions}
          disabled={!access.canManageRoles}
        />
        <Table
          rowKey="modelId"
          pagination={false}
          dataSource={currentRoleModels}
          columns={[
            { title: t('模块ID'), dataIndex: 'modelId' },
            { title: t('模块名称'), dataIndex: 'modelName' },
            { title: t('模块英文名'), dataIndex: 'modelNameEng' },
          ]}
        />
      </ModalForm>
    </PageContainer>
  );
};

export default RolePage;
