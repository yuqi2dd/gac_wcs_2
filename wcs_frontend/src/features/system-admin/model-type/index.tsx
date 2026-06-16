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
import React, { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createModelType,
  deleteModelType,
  getModelTypeDetail,
  queryModelTypes,
  updateModelType,
} from './api';
import { ModelTypeModal } from './components/ModelTypeModal';
import type {
  ModelTypeCreatePayload,
  ModelTypeFilters,
  ModelTypeRecord,
  ModelTypeUpdatePayload,
} from './types';

const ModelTypePage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<ModelTypeRecord | undefined>();
  const [viewRecord, setViewRecord] = useState<ModelTypeRecord | undefined>();
  const [viewOpen, setViewOpen] = useState(false);

  const columns: ProColumns<ModelTypeRecord>[] = [
    { title: t('模块类型ID'), dataIndex: 'modelTypeId', width: 160 },
    { title: t('模块类型名称'), dataIndex: 'modeltypeName', ellipsis: true },
    {
      title: t('模块类型英文名'),
      dataIndex: 'modeltypeNameEn',
      ellipsis: true,
      search: false,
    },
    {
      title: t('有效标志'),
      dataIndex: 'isvalid',
      width: 120,
      search: false,
      render: (_, record) => (
        <Tag color={record.isvalid === 'Y' ? 'success' : 'default'}>
          {record.isvalid === 'Y' ? t('有效') : t('无效')}
        </Tag>
      ),
    },
    { title: t('图标'), dataIndex: 'icon', ellipsis: true, search: false },
    {
      title: t('显示顺序'),
      dataIndex: 'sort',
      width: 120,
      search: false,
    },
  ];

  const descriptionColumns = [
    { title: t('模块类型ID'), dataIndex: 'modelTypeId' },
    { title: t('模块类型名称'), dataIndex: 'modeltypeName' },
    { title: t('模块类型英文名'), dataIndex: 'modeltypeNameEn' },
    {
      title: t('有效标志'),
      dataIndex: 'isvalid',
      renderText: (value: string) => (value === 'Y' ? t('有效') : t('无效')),
    },
    { title: t('图标'), dataIndex: 'icon' },
    { title: t('显示顺序'), dataIndex: 'sort' },
  ];

  const reloadTable = () => actionRef.current?.reload();

  return (
    <PageContainer
      title={t('模块类型管理')}
      subTitle={t('系统管理首批迁移菜单，作为 React CRUD 页面模板。')}
    >
      <ProTable<ModelTypeRecord, ModelTypeFilters>
        rowKey="modelTypeId"
        actionRef={actionRef}
        columns={[
          ...columns,
          {
            title: t('操作'),
            valueType: 'option',
            width: 220,
            render: (_, record) => (
              <Space size={1}>
                <Button
                  type="link"
                  onClick={async () => {
                    const detail = await getModelTypeDetail(record.modelTypeId);
                    setViewRecord(detail);
                    setViewOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {access.canManageModelTypes ? (
                  <Button
                    type="link"
                    onClick={async () => {
                      const detail = await getModelTypeDetail(record.modelTypeId);
                      setCurrentRecord(detail);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                ) : null}
                {access.canManageModelTypes ? (
                  <Popconfirm
                    title={`${t('确认删除模块类型')} ${record.modelTypeId}？`}
                    onConfirm={async () => {
                      await deleteModelType(record.modelTypeId);
                      message.success(t('模块类型删除成功'));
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
        search={{ labelWidth: 120 }}
        toolBarRender={() =>
          access.canManageModelTypes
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
                  {t('新增模块类型')}
                </Button>,
              ]
            : []
        }
        request={async (params) => {
          const page = await queryModelTypes({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters: {
              modelTypeId: params.modelTypeId,
              modeltypeName: params.modeltypeName,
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

      <ModelTypeModal
        mode={modalMode}
        open={modalOpen}
        initialValues={currentRecord}
        onOpenChange={setModalOpen}
        onSubmit={async (values) => {
          if (modalMode === 'create') {
            await createModelType(values as ModelTypeCreatePayload);
            message.success(t('模块类型创建成功'));
          } else if (currentRecord) {
            await updateModelType(
              currentRecord.modelTypeId,
              values as ModelTypeUpdatePayload,
            );
            message.success(t('模块类型更新成功'));
          }
          reloadTable();
        }}
      />

      <Drawer
        title={t('查看模块类型')}
        width={520}
        open={viewOpen}
        onClose={() => setViewOpen(false)}
        destroyOnHidden
      >
        {viewRecord ? (
          <ProDescriptions<ModelTypeRecord>
            column={1}
            dataSource={viewRecord}
            columns={descriptionColumns}
          />
        ) : null}
      </Drawer>
    </PageContainer>
  );
};

export default ModelTypePage;
