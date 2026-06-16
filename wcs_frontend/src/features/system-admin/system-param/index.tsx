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
  createSystemParam,
  deleteSystemParam,
  getSystemParamOptions,
  querySystemParams,
  updateSystemParam,
} from './api';
import { SystemParamModal } from './components/SystemParamModal';
import type {
  SystemParamCreatePayload,
  SystemParamFilters,
  SystemParamOptions,
  SystemParamRecord,
  SystemParamUpdatePayload,
} from './types';

const SystemParamPage: React.FC = () => {
  const { t } = useTranslation();
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [modalOpen, setModalOpen] = useState(false);
  const [currentRecord, setCurrentRecord] = useState<SystemParamRecord>();
  const [viewRecord, setViewRecord] = useState<SystemParamRecord>();
  const [viewOpen, setViewOpen] = useState(false);
  const [options, setOptions] = useState<SystemParamOptions>({
    orgForParam: [],
    taskTypeForParam: [],
    yesOrNo: [
      { value: 'Y', label: 'Y' },
      { value: 'N', label: 'N' },
    ],
  });

  useEffect(() => {
    void getSystemParamOptions().then(setOptions);
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  const columns: ProColumns<SystemParamRecord>[] = [
    { title: t('公司'), dataIndex: 'orgId', width: 120 },
    { title: t('任务类型'), dataIndex: 'taskTypeId', width: 120 },
    { title: t('参数名称'), dataIndex: 'paramName', width: 180 },
    { title: t('参数值'), dataIndex: 'paramValue', ellipsis: true },
    {
      title: t('参数描述'),
      dataIndex: 'paramDescI18N',
      ellipsis: true,
      search: false,
    },
    {
      title: t('有效标志'),
      dataIndex: 'isvalid',
      width: 120,
      render: (_, record) => (
        <Tag color={record.isvalid === 'Y' ? 'success' : 'default'}>
          {record.isvalid === 'Y' ? t('启用') : t('停用')}
        </Tag>
      ),
    },
    {
      title: t('最后更新时间'),
      dataIndex: 'updateDate',
      width: 180,
      search: false,
    },
  ];

  return (
    <PageContainer
      title={t('系统参数管理')}
      subTitle={t('系统参数页面，支持查询、新增、编辑、删除和下拉选项加载。')}
    >
      <ProTable<SystemParamRecord, SystemParamFilters>
        rowKey={(record) =>
          `${record.orgId}-${record.taskTypeId}-${record.paramName}`
        }
        actionRef={actionRef}
        columns={[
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
                  onClick={() => {
                    setViewRecord(record);
                    setViewOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {access.canManageSystemParams ? (
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={() => {
                      setCurrentRecord(record);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                ) : null}
                {access.canManageSystemParams ? (
                  <Popconfirm
                    title={t('确认删除系统参数 {{paramKey}}？', {
                      paramKey: `${record.orgId}/${record.taskTypeId}/${record.paramName}`,
                    })}
                    onConfirm={async () => {
                      await deleteSystemParam(
                        record.orgId,
                        record.taskTypeId,
                        record.paramName,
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
        search={{ labelWidth: 110 }}
        toolBarRender={() =>
          access.canManageSystemParams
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
                  {t('新增系统参数')}
                </Button>,
              ]
            : []
        }
        request={async (params) => {
          const page = await querySystemParams({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters: {
              paramName: params.paramName,
              paramValue: params.paramValue,
              isvalid: params.isvalid,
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

      <SystemParamModal
        mode={modalMode}
        open={modalOpen}
        options={options}
        initialValues={currentRecord}
        onOpenChange={setModalOpen}
        onSubmit={async (values) => {
          if (modalMode === 'create') {
            await createSystemParam(values as SystemParamCreatePayload);
            message.success(t('创建成功'));
          } else if (currentRecord) {
            await updateSystemParam(
              currentRecord.orgId,
              currentRecord.taskTypeId,
              currentRecord.paramName,
              values as SystemParamUpdatePayload,
            );
            message.success(t('更新成功'));
          }
          reloadTable();
        }}
      />

      <Drawer
        title={t('查看系统参数')}
        width={640}
        open={viewOpen}
        onClose={() => setViewOpen(false)}
        destroyOnHidden
      >
        {viewRecord ? (
          <ProDescriptions<SystemParamRecord>
            column={2}
            dataSource={viewRecord}
            columns={[
              { title: t('公司'), dataIndex: 'orgId' },
              { title: t('任务类型'), dataIndex: 'taskTypeId' },
              { title: t('参数名称'), dataIndex: 'paramName' },
              { title: t('参数值'), dataIndex: 'paramValue' },
              { title: t('参数描述'), dataIndex: 'paramDesc' },
              { title: t('参数描述英文'), dataIndex: 'paramDescEn' },
              { title: t('参数描述展示'), dataIndex: 'paramDescI18N' },
              {
                title: t('有效标志'),
                dataIndex: 'isvalid',
                renderText: (value: string) =>
                  value === 'Y' ? t('启用') : t('停用'),
              },
              { title: t('最后更新时间'), dataIndex: 'updateDate' },
            ]}
          />
        ) : null}
      </Drawer>
    </PageContainer>
  );
};

export default SystemParamPage;
