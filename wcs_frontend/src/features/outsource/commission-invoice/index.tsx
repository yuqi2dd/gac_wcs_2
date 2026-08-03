import {
  addCommissionInvoice,
  deleteCommissionInvoice,
  downloadCommissionInvoice,
  getCommissionInvoicePreAdd,
  queryCommissionInvoices,
} from './api';
import { CommissionInvoiceModal } from './components/CommissionInvoiceModal';
import type {
  CommissionInvoiceDto,
  CommissionInvoiceOption,
} from './types';
import {
  DeleteOutlined,
  DownloadOutlined,
  PlusOutlined,
} from '@ant-design/icons';
import {
  type ActionType,
  PageContainer,
  ProTable,
} from '@ant-design/pro-components';
import type { ProColumns } from '@ant-design/pro-components';
import { useAccess } from '@umijs/max';
import { App, Button, Popconfirm, Space } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

/**
 * 外包佣金发票管理页。
 * 支持按公司/结算月份查询、新增上传、下载与创建人删除。
 */
const CommissionInvoicePage: React.FC = () => {
  const access = useAccess();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const { message } = App.useApp();
  const { t } = useTranslation();
  const [modalOpen, setModalOpen] = useState(false);
  const [agentOptions, setAgentOptions] = useState<CommissionInvoiceOption[]>(
    [],
  );

  useEffect(() => {
    void getCommissionInvoicePreAdd()
      .then((response) => setAgentOptions(response.agents ?? []))
      .catch(() => setAgentOptions([]));
  }, []);

  const reloadTable = () => actionRef.current?.reload();

  const columns: ProColumns<CommissionInvoiceDto>[] = [
    {
      title: t('外包公司'),
      dataIndex: 'companyId',
      valueType: 'select',
      fieldProps: {
        options: agentOptions.map((item) => ({
          value: item.value,
          label: item.label,
        })),
        allowClear: true,
        showSearch: true,
        optionFilterProp: 'label',
        placeholder: t('外包公司'),
      },
      render: (_, record) => record.companyName || record.companyId,
    },
    {
      title: t('结算服务费金额'),
      dataIndex: 'settlementAmt',
      search: false,
    },
    {
      title: t('结算服务费月份'),
      dataIndex: 'settlementMonth',
      valueType: 'dateMonth',
      fieldProps: {
        format: 'YYYY-MM',
        style: { width: '100%', minWidth: 160 },
      },
    },
    {
      title: t('服务费提交日期'),
      dataIndex: 'createDt',
      search: false,
      width: 180,
    },
    {
      title: t('佣金发票附件名'),
      dataIndex: 'atmtName',
      search: false,
      ellipsis: true,
    },
    {
      title: t('操作'),
      valueType: 'option',
      width: 180,
      search: false,
      render: (_, record) => (
        <Space size={0}>
          <Button
            type="link"
            icon={<DownloadOutlined />}
            onClick={async () => {
              try {
                await downloadCommissionInvoice(record.seq, record.atmtName);
                message.success(t('下载成功'));
              } catch (error) {
                message.error(
                  error instanceof Error ? error.message : t('附件下载失败'),
                );
              }
            }}
          >
            {t('下载')}
          </Button>
          {access.canManageCommissionInvoice && record.canDelete ? (
            <Popconfirm
              title={t('是否确认删除此文件？')}
              onConfirm={async () => {
                await deleteCommissionInvoice(record.seq);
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
  ];

  return (
    <PageContainer
      title={t('外包佣金发票管理')}
      subTitle={t('维护外包佣金发票附件，支持上传、下载与删除。')}
    >
      <ProTable<CommissionInvoiceDto>
        rowKey="seq"
        actionRef={actionRef}
        columns={columns}
        search={{
          labelWidth: 140,
          defaultCollapsed: false,
          span: 8,
        }}
        toolBarRender={() =>
          access.canManageCommissionInvoice
            ? [
                <Button
                  key="create"
                  type="primary"
                  icon={<PlusOutlined />}
                  onClick={async () => {
                    const response = await getCommissionInvoicePreAdd();
                    setAgentOptions(response.agents ?? []);
                    setModalOpen(true);
                  }}
                >
                  {t('新增')}
                </Button>,
              ]
            : []
        }
        request={async (params) => {
          const settlementMonth =
            typeof params.settlementMonth === 'string'
              ? params.settlementMonth
              : (
                  params.settlementMonth as
                    | { format?: (pattern: string) => string }
                    | undefined
                )?.format?.('YYYY-MM');
          const response = await queryCommissionInvoices({
            companyId: params.companyId as string | undefined,
            settlementMonth,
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

      {access.canManageCommissionInvoice ? (
        <CommissionInvoiceModal
          open={modalOpen}
          agents={agentOptions}
          onOpenChange={setModalOpen}
          onSubmit={async (values) => {
            await addCommissionInvoice(values);
            message.success(t('创建成功'));
            setModalOpen(false);
            reloadTable();
          }}
        />
      ) : null}
    </PageContainer>
  );
};

export default CommissionInvoicePage;
