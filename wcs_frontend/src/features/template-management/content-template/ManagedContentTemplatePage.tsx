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
import { App, Button, Modal, Popconfirm, Space, Tag } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createManagedTemplate,
  deleteManagedTemplate,
  getManagedTemplateDetail,
  getManagedTemplatePreAdd,
  getManagedTemplatePreUpdate,
  queryManagedTemplates,
  updateManagedTemplate,
} from './api';
import { ContentTemplateModal } from './ContentTemplateModal';
import type {
  ManagedTemplateFeatureConfig,
  ManagedTemplateListItem,
  ManagedTemplatePreloadResponse,
  ManagedTemplateRecord,
  ManagedTemplateSaveRequest,
  OptionItem,
} from './types';

type ManagedContentTemplatePageProps = {
  config: ManagedTemplateFeatureConfig;
  canManage: boolean;
};

export const ManagedContentTemplatePage: React.FC<
  ManagedContentTemplatePageProps
> = ({ config, canManage }) => {
  const { t } = useTranslation();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<ManagedTemplateRecord>();
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailRecord, setDetailRecord] = useState<ManagedTemplateRecord>();
  const [contentTypeName, setContentTypeName] = useState('');
  const [defaultDisableFlag, setDefaultDisableFlag] = useState('N');
  const [disableFlagOptions, setDisableFlagOptions] = useState<OptionItem[]>(
    [],
  );
  const [placeholderOptions, setPlaceholderOptions] = useState<OptionItem[]>([]);

  const loadPreAdd = async () => {
    const response = await getManagedTemplatePreAdd(config.apiBasePath);
    applyPreloadResponse(response);
  };

  const applyPreloadResponse = (response: ManagedTemplatePreloadResponse) => {
    setContentTypeName(response.contentTypeName);
    setDefaultDisableFlag(response.defaultDisableFlag);
    setDisableFlagOptions(response.disableFlagOptions ?? []);
    setPlaceholderOptions(response.placeholderOptions ?? []);
  };

  useEffect(() => {
    void loadPreAdd();
  }, [config.apiBasePath]);

  const reloadTable = () => actionRef.current?.reload();

  const columns: ProColumns<ManagedTemplateListItem>[] = [
    {
      title: t('模板代码'),
      dataIndex: 'contentTemplateId',
      width: 160,
    },
    {
      title: t('模板名称'),
      dataIndex: 'contentTemplateName',
      ellipsis: true,
    },
  ];

  if (config.showDisableFlag) {
    columns.push({
      title: t('停用标识'),
      dataIndex: 'disableFlag',
      width: 120,
      render: (_, record) => (
        <Tag color={record.disableFlag === 'Y' ? 'error' : 'success'}>
          {record.disableFlag}
        </Tag>
      ),
      search: false,
    });
  }

  return (
    <PageContainer title={t(config.pageTitle)} subTitle={t(config.pageSubtitle)}>
      <ProTable<ManagedTemplateListItem>
        rowKey="contentTemplateId"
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
                  icon={<EyeOutlined />}
                  onClick={async () => {
                    setDetailRecord(
                      await getManagedTemplateDetail(
                        config.apiBasePath,
                        record.contentTemplateId,
                      ),
                    );
                    setDetailOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {canManage ? (
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={async () => {
                      const response = await getManagedTemplatePreUpdate(
                        config.apiBasePath,
                        record.contentTemplateId,
                      );
                      applyPreloadResponse(response);
                      setCurrentRecord(response.record ?? undefined);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                ) : null}
                {canManage ? (
                  <Popconfirm
                    title={t(config.deleteConfirmTitle, {
                      id: record.contentTemplateId,
                    })}
                    onConfirm={async () => {
                      await deleteManagedTemplate(
                        config.apiBasePath,
                        record.contentTemplateId,
                      );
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
        search={{
          labelWidth: 96,
          defaultCollapsed: false,
        }}
        toolBarRender={() =>
          canManage
            ? [
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={async () => {
                    const response = await getManagedTemplatePreAdd(
                      config.apiBasePath,
                    );
                    applyPreloadResponse(response);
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
          const page = await queryManagedTemplates(config.apiBasePath, {
            contentTemplateId: params.contentTemplateId as string | undefined,
            contentTemplateName: params.contentTemplateName as string | undefined,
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

      {canManage ? (
        <ContentTemplateModal
          config={config}
          mode={modalMode}
          open={modalOpen}
          initialValues={currentRecord}
          contentTypeName={contentTypeName}
          defaultDisableFlag={defaultDisableFlag}
          disableFlagOptions={disableFlagOptions}
          placeholderOptions={placeholderOptions}
          onOpenChange={setModalOpen}
          onSubmit={async (values: ManagedTemplateSaveRequest) => {
            if (modalMode === 'create') {
              await createManagedTemplate(config.apiBasePath, values);
              message.success(t('创建成功'));
            } else {
              await updateManagedTemplate(config.apiBasePath, {
                ...values,
                id: currentRecord?.contentTemplateId,
              });
              message.success(t('更新成功'));
            }
            setModalOpen(false);
            reloadTable();
          }}
        />
      ) : null}

      <Modal
        title={t(config.detailTitle)}
        open={detailOpen}
        footer={null}
        onCancel={() => setDetailOpen(false)}
        destroyOnHidden
        width={760}
      >
        {detailRecord ? (
          <ProDescriptions<ManagedTemplateRecord>
            column={2}
            dataSource={detailRecord}
            columns={[
              { title: t('模板代码'), dataIndex: 'contentTemplateId' },
              { title: t('模板类型'), dataIndex: 'contentTypeName' },
              { title: t('模板名称'), dataIndex: 'contentTemplateName', span: 2 },
              ...(config.showDisableFlag
                ? [{ title: t('停用标识'), dataIndex: 'disableFlag' as const }]
                : []),
              {
                title: t('模板内容'),
                dataIndex: 'contentTemplateDocument',
                span: 2,
              },
            ]}
          />
        ) : null}
      </Modal>
    </PageContainer>
  );
};
