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
import { App, Button, Modal, Popconfirm, Space } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import {
  createChannelTemplateAuth,
  deleteChannelTemplateAuth,
  getChannelTemplateAuthDetail,
  getChannelTemplateAuthPreAdd,
  getChannelTemplateAuthPreUpdate,
  queryChannelTemplateAuths,
  updateChannelTemplateAuth,
} from './api';
import { ChannelTemplateAuthModal } from './components/ChannelTemplateAuthModal';
import type {
  ChannelTemplateAuthDetailResponse,
  ChannelTemplateAuthRecord,
  ChannelTemplateAuthSaveRequest,
  OptionItem,
} from './types';

const ChannelTemplateAuthPage: React.FC = () => {
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [currentRecord, setCurrentRecord] = useState<ChannelTemplateAuthRecord>();
  const [taskCategoryOptions, setTaskCategoryOptions] = useState<OptionItem[]>(
    [],
  );
  const [contentTypeOptions, setContentTypeOptions] = useState<OptionItem[]>([]);
  const [contentTemplateOptions, setContentTemplateOptions] = useState<
    OptionItem[]
  >([]);
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailRecord, setDetailRecord] =
    useState<ChannelTemplateAuthDetailResponse>();

  useEffect(() => {
    void getChannelTemplateAuthPreAdd().then((response) => {
      setTaskCategoryOptions(response.taskCategoryOptions ?? []);
      setContentTypeOptions(response.contentTypeOptions ?? []);
      setContentTemplateOptions(response.contentTemplateOptions ?? []);
    });
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  const columns: ProColumns<ChannelTemplateAuthRecord>[] = [
    {
      title: '任务队列名称',
      dataIndex: 'taskCategoryName',
    },
    {
      title: '模板名称',
      dataIndex: 'contentTemplateName',
    },
  ];

  return (
    <PageContainer
      title="渠道模板权限管理"
      subTitle="维护任务队列与渠道模板的授权关系。"
    >
      <ProTable<ChannelTemplateAuthRecord>
        rowKey="id"
        actionRef={actionRef}
        columns={[
          ...columns,
          {
            title: '操作',
            valueType: 'option',
            width: 180,
            render: (_, record) => (
              <Space size={0}>
                <Button
                  type="link"
                  icon={<EyeOutlined />}
                  onClick={async () => {
                    const detail = await getChannelTemplateAuthDetail(record.id);
                    setDetailRecord(detail);
                    setDetailOpen(true);
                  }}
                >
                  查看
                </Button>
                {access.canManageChannelTemplateAuth ? (
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={async () => {
                      const response = await getChannelTemplateAuthPreUpdate(
                        record.id,
                      );
                      setTaskCategoryOptions(response.taskCategoryOptions ?? []);
                      setContentTypeOptions(response.contentTypeOptions ?? []);
                      setContentTemplateOptions(
                        response.contentTemplateOptions ?? [],
                      );
                      setCurrentRecord(response.record);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    编辑
                  </Button>
                ) : null}
                {access.canManageChannelTemplateAuth ? (
                  <Popconfirm
                    title={`确认删除渠道模板权限记录 ${record.taskCategoryName} / ${record.contentTemplateName}？`}
                    onConfirm={async () => {
                      await deleteChannelTemplateAuth(record.id);
                      message.success('删除成功');
                      reloadTable();
                    }}
                  >
                    <Button type="link" danger icon={<DeleteOutlined />}>
                      删除
                    </Button>
                  </Popconfirm>
                ) : null}
              </Space>
            ),
          },
        ]}
        search={false}
        options={false}
        toolBarRender={() =>
          access.canManageChannelTemplateAuth
            ? [
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={async () => {
                    const response = await getChannelTemplateAuthPreAdd();
                    setTaskCategoryOptions(response.taskCategoryOptions ?? []);
                    setContentTypeOptions(response.contentTypeOptions ?? []);
                    setContentTemplateOptions(
                      response.contentTemplateOptions ?? [],
                    );
                    setCurrentRecord(undefined);
                    setModalMode('create');
                    setModalOpen(true);
                  }}
                >
                  新增
                </Button>,
              ]
            : []
        }
        request={async (params) => {
          const page = await queryChannelTemplateAuths({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
          });

          return {
            data: page.items,
            success: true,
            total: page.total,
          };
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
      />

      {access.canManageChannelTemplateAuth ? (
        <ChannelTemplateAuthModal
          mode={modalMode}
          open={modalOpen}
          initialValues={currentRecord}
          taskCategoryOptions={taskCategoryOptions}
          contentTypeOptions={contentTypeOptions}
          contentTemplateOptions={contentTemplateOptions}
          onOpenChange={setModalOpen}
          onSubmit={async (values: ChannelTemplateAuthSaveRequest) => {
            if (modalMode === 'create') {
              await createChannelTemplateAuth(values);
              message.success('创建成功');
            } else {
              await updateChannelTemplateAuth({
                ...values,
                id: currentRecord?.id,
              });
              message.success('更新成功');
            }
            setModalOpen(false);
            reloadTable();
          }}
        />
      ) : null}

      <Modal
        title="查看渠道模板权限管理"
        open={detailOpen}
        footer={null}
        onCancel={() => setDetailOpen(false)}
        destroyOnHidden
        width={720}
      >
        <ProDescriptions<ChannelTemplateAuthDetailResponse>
          column={1}
          dataSource={detailRecord}
          columns={[
            { title: '任务队列名称', dataIndex: 'taskCategoryName' },
            { title: '模板类型', dataIndex: 'contentTypeName' },
            { title: '模板名称', dataIndex: 'contentTemplateName' },
          ]}
        />
      </Modal>
    </PageContainer>
  );
};

export default ChannelTemplateAuthPage;
