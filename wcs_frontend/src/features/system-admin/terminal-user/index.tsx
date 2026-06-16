import {
  DeleteOutlined,
  EditOutlined,
  EyeOutlined,
  PlusOutlined,
} from '@ant-design/icons';
import {
  type ActionType,
  PageContainer,
  ProDescriptions,
  ProTable,
} from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Drawer, Popconfirm, Space, Tag } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  checkTerminalUserAdd,
  createTerminalUser,
  deleteTerminalUser,
  getTerminalUserDetail,
  getTerminalUserPreAdd,
  queryTerminalUsers,
  updateTerminalUser,
} from './api';
import { TerminalUserModal } from './components/TerminalUserModal';
import type {
  TerminalUserCreatePayload,
  TerminalUserFilters,
  TerminalUserPreAddResponse,
  TerminalUserRecord,
  TerminalUserUpdatePayload,
} from './types';

const TerminalUserPage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<TerminalUserRecord>();
  const [viewRecord, setViewRecord] = useState<TerminalUserRecord>();
  const [viewOpen, setViewOpen] = useState(false);
  const [preAdd, setPreAdd] = useState<TerminalUserPreAddResponse>({
    validOptions: [
      { value: 'Y', labelKey: '有效' },
      { value: 'N', labelKey: '无效' },
    ],
    monitorOptions: [
      { value: 'Y', labelKey: '监控' },
      { value: 'N', labelKey: '不监控' },
    ],
    leaderOptions: [
      { value: 'Y', labelKey: '主管' },
      { value: 'N', labelKey: '非主管' },
    ],
  });

  useEffect(() => {
    void getTerminalUserPreAdd().then(setPreAdd);
  }, []);

  const reloadTable = () => actionRef.current?.reload();
  const renderValid = (value: string | null | undefined) =>
    value === 'Y' ? t('有效') : t('无效');
  const renderMonitor = (value: string | null | undefined) =>
    value === 'Y' ? t('监控') : t('不监控');
  const renderLeader = (value: string | null | undefined) =>
    value === 'Y' ? t('主管') : t('非主管');

  const columns: ProColumns<TerminalUserRecord>[] = [
    { title: t('用户ID'), dataIndex: 'userId', width: 180 },
    { title: t('终端号'), dataIndex: 'terminalId', width: 160 },
    { title: t('岗位ID'), dataIndex: 'positionId', width: 160 },
    {
      title: t('有效状态'),
      dataIndex: 'isValid',
      width: 120,
      render: (_, record) => (
        <Tag color={record.isValid === 'Y' ? 'success' : 'default'}>
          {renderValid(record.isValid)}
        </Tag>
      ),
    },
    {
      title: t('是否监控'),
      dataIndex: 'isMonitor',
      width: 120,
      search: false,
      render: (_, record) => renderMonitor(record.isMonitor),
    },
    {
      title: t('是否主管'),
      dataIndex: 'isLeader',
      width: 120,
      search: false,
      render: (_, record) => renderLeader(record.isLeader),
    },
    {
      title: t('创建时间'),
      dataIndex: 'createDatetime',
      width: 180,
      search: false,
    },
    {
      title: t('更新时间'),
      dataIndex: 'updateDatetime',
      width: 180,
      search: false,
    },
  ];

  return (
    <PageContainer
      title={t('终端用户管理')}
      subTitle={t('终端用户页面，支持查询、新增、编辑、删除和重复校验。')}
    >
      <ProTable<TerminalUserRecord, TerminalUserFilters>
        rowKey="id"
        actionRef={actionRef}
        columns={[
          {
            title: t('用户ID'),
            dataIndex: 'userId',
            hideInTable: true,
          },
          {
            title: t('终端号'),
            dataIndex: 'terminalId',
            hideInTable: true,
          },
          {
            title: t('岗位ID'),
            dataIndex: 'positionId',
            hideInTable: true,
          },
          {
            title: t('有效状态'),
            dataIndex: 'isValid',
            valueType: 'select',
            hideInTable: true,
            valueEnum: {
              Y: { text: t('有效') },
              N: { text: t('无效') },
            },
          },
          ...columns,
          {
            title: t('操作'),
            valueType: 'option',
            width: 220,
            render: (_, record) => (
              <Space size={0}>
                <Button
                  type="link"
                  icon={<EyeOutlined />}
                  onClick={async () => {
                    const detail = await getTerminalUserDetail(record.id);
                    setViewRecord(detail);
                    setViewOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {access.canManageTerminalUsers ? (
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={async () => {
                      const detail = await getTerminalUserDetail(record.id);
                      setCurrentRecord(detail);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                ) : null}
                {access.canManageTerminalUsers ? (
                  <Popconfirm
                    title={t('确认删除终端用户 {{userKey}}？', {
                      userKey: `${record.userId}/${record.terminalId}`,
                    })}
                    onConfirm={async () => {
                      await deleteTerminalUser({ id: record.id });
                      message.success(t('删除成功'));
                      reloadTable();
                    }}
                  >
                    <Button type="link" danger icon={<DeleteOutlined />}>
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
          access.canManageTerminalUsers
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
                  {t('新增终端用户')}
                </Button>,
              ]
            : []
        }
        request={async (params) => {
          const response = await queryTerminalUsers({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
            userId: params.userId,
            terminalId: params.terminalId,
            positionId: params.positionId,
            isValid: params.isValid ?? undefined,
          });

          return {
            data: response.items,
            success: true,
            total: response.total,
          };
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
      />

      <TerminalUserModal
        mode={modalMode}
        open={modalOpen}
        initialValues={currentRecord}
        validOptions={preAdd.validOptions}
        monitorOptions={preAdd.monitorOptions}
        leaderOptions={preAdd.leaderOptions}
        onOpenChange={setModalOpen}
        onSubmit={async (values) => {
          const payload = values as
            | TerminalUserCreatePayload
            | TerminalUserUpdatePayload;

          const duplicate = await checkTerminalUserAdd({
            userId: payload.userId,
            terminalId: payload.terminalId,
            excludeId: 'id' in payload ? payload.id : undefined,
          });

          if (duplicate.ajaxString === 'Y') {
            throw new Error(t('用户ID和终端号已存在'));
          }

          if (modalMode === 'create') {
            await createTerminalUser(payload as TerminalUserCreatePayload);
            message.success(t('创建成功'));
          } else {
            await updateTerminalUser(payload as TerminalUserUpdatePayload);
            message.success(t('更新成功'));
          }
          reloadTable();
        }}
      />

      <Drawer
        title={t('查看终端用户')}
        width={640}
        open={viewOpen}
        onClose={() => setViewOpen(false)}
        destroyOnHidden
      >
        {viewRecord ? (
          <ProDescriptions<TerminalUserRecord>
            column={2}
            dataSource={viewRecord}
            columns={[
              { title: t('用户ID'), dataIndex: 'userId' },
              { title: t('终端号'), dataIndex: 'terminalId' },
              { title: t('岗位ID'), dataIndex: 'positionId' },
              {
                title: t('有效状态'),
                dataIndex: 'isValid',
                renderText: (value: string) => renderValid(value),
              },
              {
                title: t('是否监控'),
                dataIndex: 'isMonitor',
                renderText: (value: string) => renderMonitor(value),
              },
              {
                title: t('是否主管'),
                dataIndex: 'isLeader',
                renderText: (value: string) => renderLeader(value),
              },
              { title: t('创建用户'), dataIndex: 'createUser' },
              { title: t('创建时间'), dataIndex: 'createDatetime' },
              { title: t('更新用户'), dataIndex: 'updateUser' },
              { title: t('更新时间'), dataIndex: 'updateDatetime' },
            ]}
          />
        ) : null}
      </Drawer>
    </PageContainer>
  );
};

export default TerminalUserPage;
