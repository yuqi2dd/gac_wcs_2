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
import { App, Button, Modal, Popconfirm, Space, Tag } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createSmsTemplate,
  deleteSmsTemplate,
  getSmsTemplateDetail,
  getSmsTemplatePreAdd,
  getSmsTemplatePreUpdate,
  querySmsTemplates,
  updateSmsTemplate,
} from './api';
import { SmsTemplateModal } from './components/SmsTemplateModal';
import type {
  OptionItem,
  SmsTemplateListItem,
  SmsTemplatePreloadResponse,
  SmsTemplateRecord,
  SmsTemplateSaveRequest,
} from './types';

const SmsTemplatePage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<SmsTemplateRecord>();
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailRecord, setDetailRecord] = useState<SmsTemplateRecord>();
  const [contentTypeName, setContentTypeName] = useState('');
  const [defaultDisableFlag, setDefaultDisableFlag] = useState('N');
  const [disableFlagOptions, setDisableFlagOptions] = useState<OptionItem[]>(
    [],
  );
  const [placeholderOptions, setPlaceholderOptions] = useState<OptionItem[]>([]);

  const loadPreAdd = async () => {
    const response = await getSmsTemplatePreAdd();
    applyPreloadResponse(response);
  };

  const applyPreloadResponse = (response: SmsTemplatePreloadResponse) => {
    setContentTypeName(response.contentTypeName);
    setDefaultDisableFlag(response.defaultDisableFlag);
    setDisableFlagOptions(response.disableFlagOptions ?? []);
    setPlaceholderOptions(response.placeholderOptions ?? []);
  };

  useEffect(() => {
    void loadPreAdd();
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  const columns: ProColumns<SmsTemplateListItem>[] = [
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
    {
      title: t('停用标识'),
      dataIndex: 'disableFlag',
      width: 120,
      render: (_, record) => (
        <Tag color={record.disableFlag === 'Y' ? 'error' : 'success'}>
          {record.disableFlag}
        </Tag>
      ),
      search: false,
    },
  ];

  return (
    <PageContainer
      title={t('短信模板')}
      subTitle={t('维护短信模板内容、停用标识与短信属性占位符。')}
    >
      <ProTable<SmsTemplateListItem>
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
                      await getSmsTemplateDetail(record.contentTemplateId),
                    );
                    setDetailOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {access.canManageSmsTemplates ? (
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={async () => {
                      const response = await getSmsTemplatePreUpdate(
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
                {access.canManageSmsTemplates ? (
                  <Popconfirm
                    title={t('确认删除短信模板 {{id}}？', {
                      id: record.contentTemplateId,
                    })}
                    onConfirm={async () => {
                      await deleteSmsTemplate(record.contentTemplateId);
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
          access.canManageSmsTemplates
            ? [
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={async () => {
                    const response = await getSmsTemplatePreAdd();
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
          const page = await querySmsTemplates({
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

      {access.canManageSmsTemplates ? (
        <SmsTemplateModal
          mode={modalMode}
          open={modalOpen}
          initialValues={currentRecord}
          contentTypeName={contentTypeName}
          defaultDisableFlag={defaultDisableFlag}
          disableFlagOptions={disableFlagOptions}
          placeholderOptions={placeholderOptions}
          onOpenChange={setModalOpen}
          onSubmit={async (values: SmsTemplateSaveRequest) => {
            if (modalMode === 'create') {
              await createSmsTemplate(values);
              message.success(t('创建成功'));
            } else {
              await updateSmsTemplate({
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
        title={t('查看短信模板')}
        open={detailOpen}
        footer={null}
        onCancel={() => setDetailOpen(false)}
        destroyOnHidden
        width={760}
      >
        {detailRecord ? (
          <ProDescriptions<SmsTemplateRecord>
            column={2}
            dataSource={detailRecord}
            columns={[
              { title: t('模板代码'), dataIndex: 'contentTemplateId' },
              { title: t('模板类型'), dataIndex: 'contentTypeName' },
              { title: t('模板名称'), dataIndex: 'contentTemplateName', span: 2 },
              { title: t('停用标识'), dataIndex: 'disableFlag' },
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

export default SmsTemplatePage;
