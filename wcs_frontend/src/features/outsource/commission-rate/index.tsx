import {
  DeleteOutlined,
  EditOutlined,
  PlusOutlined,
  UploadOutlined,
} from '@ant-design/icons';
import type { ProColumns } from '@ant-design/pro-components';
import {
  type ActionType,
  PageContainer,
  ProTable,
} from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Popconfirm, Space } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  createCommissionRate,
  deleteCommissionRate,
  downloadCommissionRateTemplate,
  getCommissionRatePreAdd,
  getCommissionRateView,
  queryCommissionRates,
  updateCommissionRate,
} from './api';
import CommissionRateImportModal from './components/CommissionRateImportModal';
import { CommissionRateModal } from './components/CommissionRateModal';
import type {
  CommissionRateDto,
  CommissionRateOption,
  CommissionRateSaveRequest,
} from './types';

/**
 * 佣金计算基数设定页面。
 * 支持按外包公司/类型筛选、CRUD，以及 Excel 模板下载与全量导入。
 */
const CommissionRatePage: React.FC = () => {
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const { t } = useTranslation();
  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<'create' | 'edit'>('create');
  const [importOpen, setImportOpen] = useState(false);
  const [agentOptions, setAgentOptions] = useState<CommissionRateOption[]>([]);
  const [placTypeOptions, setPlacTypeOptions] = useState<
    CommissionRateOption[]
  >([]);
  const [currentRecord, setCurrentRecord] = useState<CommissionRateDto>();
  const [downloading, setDownloading] = useState(false);

  useEffect(() => {
    void getCommissionRatePreAdd().then((response) => {
      setAgentOptions(response.agents ?? []);
      setPlacTypeOptions(response.placTypes ?? []);
    });
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  const columns: ProColumns<CommissionRateDto>[] = [
    {
      title: t('外包公司'),
      dataIndex: 'agentId',
      valueType: 'select',
      fieldProps: {
        options: agentOptions.map((item) => ({
          value: item.value,
          label: item.label,
        })),
        allowClear: true,
        showSearch: true,
      },
      render: (_, record) => record.agentName || record.agentId,
    },
    {
      title: t('外包类型'),
      dataIndex: 'placType',
      valueType: 'select',
      fieldProps: {
        options: placTypeOptions.map((item) => ({
          value: item.value,
          label: item.label,
        })),
        allowClear: true,
      },
      render: (_, record) => record.placTypeLabel || record.placType,
    },
    {
      title: t('委托当天的逾期天数范围'),
      dataIndex: 'overdueRange',
      search: false,
      render: (_, record) =>
        `${record.overdueMin ?? ''}~${record.overdueMax ?? ''}`,
    },
    {
      title: t('收回款项/控制车辆的天数'),
      dataIndex: 'repossRange',
      search: false,
      render: (_, record) =>
        `${record.repossMin ?? ''}~${record.repossMax ?? ''}`,
    },
    {
      title: t('外包费率'),
      dataIndex: 'commissionRate',
      search: false,
      render: (_, record) =>
        record.commissionRate == null ? '-' : `${record.commissionRate}%`,
    },
  ];

  const handleDownloadTemplate = async () => {
    setDownloading(true);
    try {
      await downloadCommissionRateTemplate();
      message.success(t('模板已下载'));
    } catch (error) {
      message.error(error instanceof Error ? error.message : t('模板下载失败'));
    } finally {
      setDownloading(false);
    }
  };

  return (
    <PageContainer
      title={t('佣金计算基数设定')}
      subTitle={t('维护外包公司按逾期天数与收回天数区间的佣金费率。')}
    >
      <ProTable<CommissionRateDto>
        rowKey="id"
        actionRef={actionRef}
        columns={[
          ...columns,
          {
            title: t('操作'),
            valueType: 'option',
            width: 160,
            search: false,
            render: (_, record) =>
              access.canManageCommissionRate ? (
                <Space size={0}>
                  <Button
                    type="link"
                    icon={<EditOutlined />}
                    onClick={async () => {
                      const detail = await getCommissionRateView(record.id);
                      setCurrentRecord(detail.record);
                      setModalMode('edit');
                      setModalOpen(true);
                    }}
                  >
                    {t('编辑')}
                  </Button>
                  <Popconfirm
                    title={t('确认删除该佣金计算基数？')}
                    onConfirm={async () => {
                      await deleteCommissionRate({ id: record.id });
                      message.success(t('删除成功'));
                      reloadTable();
                    }}
                  >
                    <Button type="link" danger icon={<DeleteOutlined />}>
                      {t('删除')}
                    </Button>
                  </Popconfirm>
                </Space>
              ) : null,
          },
        ]}
        toolBarRender={() => {
          if (!access.canManageCommissionRate) {
            return [];
          }
          return [
            <Button
              key="create"
              type="primary"
              icon={<PlusOutlined />}
              onClick={async () => {
                const response = await getCommissionRatePreAdd();
                setAgentOptions(response.agents ?? []);
                setPlacTypeOptions(response.placTypes ?? []);
                setCurrentRecord(undefined);
                setModalMode('create');
                setModalOpen(true);
              }}
            >
              {t('新增')}
            </Button>,
            <Button
              key="import"
              icon={<UploadOutlined />}
              onClick={() => setImportOpen(true)}
            >
              {t('导入')}
            </Button>,
            <Button
              key="template"
              loading={downloading}
              onClick={() => void handleDownloadTemplate()}
            >
              {t('下载模板')}
            </Button>,
          ];
        }}
        request={async (params) => {
          const response = await queryCommissionRates({
            agentId: (params.agentId as string) || undefined,
            placType: (params.placType as string) || undefined,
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

      {access.canManageCommissionRate ? (
        <>
          <CommissionRateModal
            mode={modalMode}
            open={modalOpen}
            initialValues={currentRecord}
            agents={agentOptions}
            placTypes={placTypeOptions}
            onOpenChange={setModalOpen}
            onSubmit={async (values: CommissionRateSaveRequest) => {
              if (modalMode === 'create') {
                await createCommissionRate(values);
                message.success(t('创建成功'));
              } else {
                await updateCommissionRate(values);
                message.success(t('更新成功'));
              }
              setModalOpen(false);
              reloadTable();
            }}
          />
          <CommissionRateImportModal
            open={importOpen}
            onClose={() => setImportOpen(false)}
            onImported={() => {
              setImportOpen(false);
              reloadTable();
            }}
          />
        </>
      ) : null}
    </PageContainer>
  );
};

export default CommissionRatePage;
