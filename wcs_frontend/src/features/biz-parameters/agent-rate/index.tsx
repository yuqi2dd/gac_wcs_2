import {
  DeleteOutlined,
  EyeOutlined,
  EditOutlined,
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
import { useTranslation } from 'react-i18next';
import {
  createAgentRate,
  deleteAgentRate,
  getAgentRatePreAdd,
  getAgentRateView,
  queryAgentRates,
  updateAgentRate,
} from './api';
import { AgentRateModal } from './components/AgentRateModal';
import type {
  AgentRateDto,
  AgentRateOption,
  AgentRateSaveRequest,
} from './types';

const rateColumns = [
  'rateFirst',
  'rateSecond',
  'rateThird',
  'rateFour',
  'rateFive',
  'rateSix',
  'rateSeven',
  'rateEight',
] as const;

const rateLabels: Record<(typeof rateColumns)[number], string> = {
  rateFirst: '一手费率',
  rateSecond: '二手费率',
  rateThird: '三手费率',
  rateFour: '四手费率',
  rateFive: '五手费率',
  rateSix: '六手费率',
  rateSeven: '七手费率',
  rateEight: '八手费率',
};

const AgentRatePage: React.FC = () => {
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const { t } = useTranslation();
  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [agentOptions, setAgentOptions] = useState<AgentRateOption[]>([]);
  const [currentRecord, setCurrentRecord] = useState<AgentRateDto>();
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailRecord, setDetailRecord] = useState<AgentRateDto>();

  useEffect(() => {
    void getAgentRatePreAdd().then((response) => {
      setAgentOptions(response.agents ?? []);
    });
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  const columns: ProColumns<AgentRateDto>[] = [
    { title: t('外包公司ID'), dataIndex: 'agentId' },
    { title: t('外包公司名称'), dataIndex: 'agentName' },
    ...rateColumns.map((field) => ({
      title: t(rateLabels[field]),
      dataIndex: field,
      search: false,
    })),
  ];

  return (
    <PageContainer
      title={t('外包公司费率管理')}
      subTitle={t('维护外包公司的一手到八手费率。')}
    >
      <ProTable<AgentRateDto>
        rowKey="agentId"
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
                  onClick={async () => {
                    const detail = await getAgentRateView(record.agentId);
                    setDetailRecord(detail.record);
                    setDetailOpen(true);
                  }}
                >
                  {t('查看')}
                </Button>
                {access.canManageAgentRates ? (
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={async () => {
                      const detail = await getAgentRateView(record.agentId);
                      setCurrentRecord(detail.record);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                ) : null}
                {access.canManageAgentRates ? (
                  <Popconfirm
                    title={t('确认删除外包公司费率 {{agentId}}？', {
                      agentId: record.agentId,
                    })}
                    onConfirm={async () => {
                      await deleteAgentRate({ agentId: record.agentId });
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
        search={false}
        toolBarRender={() =>
          access.canManageAgentRates
            ? [
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={async () => {
                    const response = await getAgentRatePreAdd();
                    setAgentOptions(response.agents ?? []);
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
          const response = await queryAgentRates({
            page: params.current ?? 1,
            size: params.pageSize ?? 10,
          });

          return {
            data: response.items,
            success: true,
            total: response.total,
          };
        }}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
      />

      {access.canManageAgentRates ? (
        <AgentRateModal
          mode={modalMode}
          open={modalOpen}
          initialValues={currentRecord}
          agents={agentOptions}
          onOpenChange={setModalOpen}
          onSubmit={async (values: AgentRateSaveRequest) => {
            if (modalMode === 'create') {
              await createAgentRate(values);
              message.success(t('创建成功'));
            } else {
              await updateAgentRate(values);
              message.success(t('更新成功'));
            }
            setModalOpen(false);
            reloadTable();
          }}
        />
      ) : null}

      <Modal
        title={t('查看外包公司费率')}
        open={detailOpen}
        footer={null}
        onCancel={() => setDetailOpen(false)}
        destroyOnHidden
        width={700}
      >
        <ProDescriptions<AgentRateDto>
          column={2}
          dataSource={detailRecord}
          columns={[
            { title: t('外包公司ID'), dataIndex: 'agentId' },
            { title: t('外包公司名称'), dataIndex: 'agentName' },
            ...rateColumns.map((field) => ({
              title: t(rateLabels[field]),
              dataIndex: field,
            })),
          ]}
        />
      </Modal>
    </PageContainer>
  );
};

export default AgentRatePage;
