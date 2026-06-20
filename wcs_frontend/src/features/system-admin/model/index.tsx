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
import { App, Button, Drawer, Popconfirm, Space } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createModel,
  deleteModel,
  getModelDetail,
  getModelTypeOptions,
  queryModels,
  updateModel,
} from './api';
import { ModelModal } from './components/ModelModal';
import type {
  ModelCreatePayload,
  ModelFilters,
  ModelRecord,
  ModelTypeOption,
  ModelUpdatePayload,
} from './types';

const ModelPage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<ModelRecord | undefined>();
  const [viewRecord, setViewRecord] = useState<ModelRecord | undefined>();
  const [viewOpen, setViewOpen] = useState(false);
  const [modelTypeOptions, setModelTypeOptions] = useState<ModelTypeOption[]>([]);

  useEffect(() => {
    void getModelTypeOptions().then(setModelTypeOptions);
  }, []);

  const columns: ProColumns<ModelRecord>[] = [
    { title: t('模块ID'), dataIndex: 'modelId', width: 140 },
    { title: t('模块名称'), dataIndex: 'modelName', ellipsis: true },
    {
      title: t('模块类型名称'),
      dataIndex: 'modelTypeName',
      hideInTable: true,
    },
    {
      title: t('模块英文名'),
      dataIndex: 'modelNameEng',
      ellipsis: true,
      search: false,
    },
    {
      title: t('模块类型名称'),
      dataIndex: 'modelTypeNameI18N',
      ellipsis: true,
      search: false,
    },
    { title: t('模块URL'), dataIndex: 'modelUrl', ellipsis: true, search: false },
    { title: t('模块KEY'), dataIndex: 'modelKey', ellipsis: true, search: false },
    { title: t('图标'), dataIndex: 'icon', search: false, ellipsis: true },
  ];

  const descriptionColumns = [
    { title: t('模块ID'), dataIndex: 'modelId' },
    { title: t('模块名称'), dataIndex: 'modelName' },
    { title: t('模块英文名'), dataIndex: 'modelNameEng' },
    { title: t('模块类型名称'), dataIndex: 'modelTypeNameI18N' },
    { title: t('模块URL'), dataIndex: 'modelUrl' },
    { title: t('模块KEY'), dataIndex: 'modelKey' },
    { title: t('图标'), dataIndex: 'icon' },
  ];

  const reloadTable = () => actionRef.current?.reload();

  return (
    <PageContainer
      title={t('模块管理')}
      subTitle={t('以模块类型下拉和真实接口为基线，沉淀系统管理页的统一 CRUD 模式。')}
    >
      <ProTable<ModelRecord, ModelFilters>
        rowKey="modelId"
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
                  key="view"
                  type="link"
                  onClick={async () => {
                    const detail = await getModelDetail(record.modelId);
                    setViewRecord(detail);
                    setViewOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {access.canManageModels ? (
                  <Button
                    key="edit"
                    type="link"
                    onClick={async () => {
                      const detail = await getModelDetail(record.modelId);
                      setCurrentRecord(detail);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                ) : null}
                {access.canManageModels ? (
                  <Popconfirm
                    key="delete"
                    title={`${t('确认删除模块')} ${record.modelId}？`}
                    onConfirm={async () => {
                      await deleteModel(record.modelId);
                      message.success(t('模块删除成功'));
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
          access.canManageModels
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
                  {t('新增模块')}
                </Button>,
              ]
            : []
        }
        request={async (params) => {
          const page = await queryModels({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters: {
              modelId: params.modelId,
              modelName: params.modelName,
              modelTypeName: params.modelTypeName,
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

      <ModelModal
        mode={modalMode}
        open={modalOpen}
        initialValues={currentRecord}
        modelTypeOptions={modelTypeOptions}
        onOpenChange={setModalOpen}
        onSubmit={async (values) => {
          if (modalMode === 'create') {
            await createModel(values as ModelCreatePayload);
            message.success(t('模块创建成功'));
          } else if (currentRecord) {
            await updateModel(currentRecord.modelId, values as ModelUpdatePayload);
            message.success(t('模块更新成功'));
          }
          reloadTable();
        }}
      />

      <Drawer
        title={t('查看模块')}
        width={560}
        open={viewOpen}
        onClose={() => setViewOpen(false)}
        destroyOnHidden
      >
        {viewRecord ? (
          <ProDescriptions<ModelRecord>
            column={1}
            dataSource={viewRecord}
            columns={descriptionColumns}
          />
        ) : null}
      </Drawer>
    </PageContainer>
  );
};

export default ModelPage;
