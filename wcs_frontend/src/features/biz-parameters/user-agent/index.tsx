/**
 * 催收员坐席映射管理页：列表查询、查看、新增、编辑、删除。
 */
import { PlusOutlined } from '@ant-design/icons';
import type { ProColumns } from '@ant-design/pro-components';
import {
  type ActionType,
  PageContainer,
  ProDescriptions,
  ProTable,
} from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Drawer, Popconfirm, Space } from 'antd';
import React, { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createUserAgent,
  getUserAgentDetail,
  getUserAgentPreAdd,
  getUserAgentPreUpdate,
  queryUserAgents,
  removeUserAgent,
  updateUserAgent,
} from './api';
import { UserAgentModal } from './components/UserAgentModal';
import type {
  UserAgentDto,
  UserAgentOption,
  UserAgentQueryFilters,
  UserAgentSaveRequest,
} from './types';

const UserAgentPage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [userOptions, setUserOptions] = useState<UserAgentOption[]>([]);
  const [currentRecord, setCurrentRecord] = useState<Partial<UserAgentDto>>();
  const [viewRecord, setViewRecord] = useState<UserAgentDto>();
  const [viewOpen, setViewOpen] = useState(false);

  const reloadTable = () => actionRef.current?.reload();

  const columns: ProColumns<UserAgentDto>[] = [
    { title: t('用户ID'), dataIndex: 'userId', width: 160 },
    { title: t('AD域用户名'), dataIndex: 'agentId', width: 180 },
    { title: t('话机号码'), dataIndex: 'phoneNum', width: 140 },
    {
      title: t('更新人'),
      dataIndex: 'modifyUser',
      search: false,
      width: 140,
    },
    {
      title: t('更新时间'),
      dataIndex: 'modifyDatetime',
      search: false,
      width: 180,
    },
  ];

  return (
    <PageContainer
      title={t('催收员坐席映射管理')}
      subTitle={t('维护催收员与坐席工号、话机号码的映射关系。')}
    >
      <ProTable<UserAgentDto, UserAgentQueryFilters>
        rowKey="seq"
        actionRef={actionRef}
        columns={[
          ...columns,
          {
            title: t('操作'),
            valueType: 'option',
            width: 200,
            search: false,
            render: (_, record) => (
              <Space size={0}>
                <Button
                  type="link"
                  onClick={async () => {
                    setViewRecord(await getUserAgentDetail(record.seq));
                    setViewOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {access.canManageUserAgents ? (
                  <Button
                    type="link"
                    onClick={async () => {
                      const response = await getUserAgentPreUpdate(record.seq);
                      setCurrentRecord(response.userAgent);
                      setUserOptions([]);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                ) : null}
                {access.canManageUserAgents ? (
                  <Popconfirm
                    title={t('确认删除催收员 {{userId}} 的坐席映射吗？', {
                      userId: record.userId,
                    })}
                    onConfirm={async () => {
                      await removeUserAgent(record.seq);
                      message.success(t('删除成功'));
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
          access.canManageUserAgents
            ? [
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={async () => {
                    const response = await getUserAgentPreAdd();
                    setUserOptions(response.users ?? []);
                    setCurrentRecord(undefined);
                    setModalMode('create');
                    setModalOpen(true);
                  }}
                >
                  {t('新增')}
                </Button>,
              ]
            : []
        }
        request={async (params) => {
          const page = await queryUserAgents({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
            filters: {
              userId: params.userId,
              agentId: params.agentId,
              phoneNum: params.phoneNum,
            },
          });

          return {
            data: page.items,
            success: true,
            total: page.total,
          };
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
      />

      <UserAgentModal
        mode={modalMode}
        open={modalOpen}
        initialValues={currentRecord}
        users={userOptions}
        onOpenChange={setModalOpen}
        onSubmit={async (values: UserAgentSaveRequest) => {
          if (modalMode === 'create') {
            await createUserAgent(values);
            message.success(t('创建成功'));
          } else {
            await updateUserAgent(values);
            message.success(t('更新成功'));
          }
          setModalOpen(false);
          reloadTable();
        }}
      />

      <Drawer
        title={t('查看催收员坐席映射')}
        width={560}
        open={viewOpen}
        onClose={() => setViewOpen(false)}
        destroyOnHidden
      >
        {viewRecord ? (
          <ProDescriptions<UserAgentDto>
            column={1}
            dataSource={viewRecord}
            columns={[
              { title: t('用户ID'), dataIndex: 'userId' },
              { title: t('AD域用户名'), dataIndex: 'agentId' },
              { title: t('话机号码'), dataIndex: 'phoneNum' },
              { title: t('更新人'), dataIndex: 'modifyUser' },
              { title: t('更新时间'), dataIndex: 'modifyDatetime' },
            ]}
          />
        ) : null}
      </Drawer>
    </PageContainer>
  );
};

export default UserAgentPage;
